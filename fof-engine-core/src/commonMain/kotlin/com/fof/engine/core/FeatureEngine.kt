package com.fof.engine.core

import com.fof.engine.analytics.AnalyticsClient
import com.fof.engine.data.AssetJsonDataSource
import com.fof.engine.data.BytesStore
import com.fof.engine.navigation.DeepLinkResolver
import com.fof.engine.navigation.NavStack
import com.fof.engine.navigation.NavTarget
import com.fof.engine.navigation.RouteDef
import com.fof.engine.runtime.BindingContext
import com.fof.engine.runtime.BindingResolver
import com.fof.engine.runtime.EngineState
import com.fof.engine.runtime.EngineAction
import com.fof.engine.spec.*
import com.fof.network.HttpClient
import com.fof.network.NetworkConfig
import com.fof.network.getBytes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.*

class FeatureEngine(
    private val bytesStore: BytesStore,
    private val analytics: AnalyticsClient,
    private val httpClient: HttpClient? = null,
    private val networkConfig: NetworkConfig = NetworkConfig(),
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
    private val engineVersion: Int = 1
) {
    private val json = SpecCodec.json
    private val assetSource = AssetJsonDataSource(bytesStore, json)

    private lateinit var envelope: FeatureEnvelope
    private lateinit var nav: NavStack
    private lateinit var routeDefs: List<RouteDef>
    private lateinit var screenById: Map<String, ScreenSpec>
    private lateinit var routeToScreen: Map<String, String>

    private val engineState = EngineState()
    private val dataStore = mutableMapOf<String, JsonElement>()
    private val _snapshot = MutableStateFlow<EngineSnapshot?>(null)
    val snapshot: StateFlow<EngineSnapshot?> = _snapshot
    
    /**
     * Get the feature configuration from the loaded envelope.
     */
    fun getFeatureConfig(): com.fof.engine.spec.FeatureConfig? = 
        if (::envelope.isInitialized) envelope.payload.config else null

    suspend fun boot(envelopePath: String, initialRouteId: String) {
        val text = bytesStore.read(envelopePath).decodeToString()
        envelope = SpecCodec.decodeEnvelope(text)

        require(envelope.minEngineVersion <= engineVersion) {
            "Spec requires engine >= ${'$'}{envelope.minEngineVersion}, current=${'$'}engineVersion"
        }
        val errors = SpecValidator.validate(envelope)
        if (errors.isNotEmpty()) {
            errors.forEach { println("Spec validation error: ${'$'}{it.path}: ${'$'}{it.message}") }
        }

        screenById = envelope.payload.screens.associateBy { it.id }
        routeToScreen = envelope.payload.routes.associate { it.id to it.screenId }
        routeDefs = envelope.payload.routes.map { RouteDef(it.id, it.path, it.deepLinks) }

        nav = NavStack(NavTarget(initialRouteId))
        enterRoute(initialRouteId, emptyMap())
    }

    fun handleDeepLink(url: String) {
        val resolved = DeepLinkResolver.resolve(url, routeDefs) ?: return
        navigate(resolved.routeId, resolved.params.mapValues { JsonPrimitive(it.value) })
    }

    fun dispatch(action: EngineAction) {
        scope.launch { handle(action) }
    }

    private suspend fun handle(action: EngineAction) {
        when (action.type) {
            "setState" -> {
                val key = (action.params["key"] as? JsonPrimitive)?.content ?: return
                val v = action.params["value"] ?: JsonNull
                engineState.set(key, v)
                publish()
            }
            "track" -> {
                val name = (action.params["name"] as? JsonPrimitive)?.content ?: return
                val props = (action.params["props"] as? JsonObject)?.toMap() ?: emptyMap()
                analytics.track(name, props)
            }
            "refresh" -> {
                val dsId = (action.params["dataSourceId"] as? JsonPrimitive)?.content ?: return
                refreshDataSource(dsId)
                publish()
            }
            "navigate" -> {
                val routeId = (action.params["routeId"] as? JsonPrimitive)?.content ?: return
                val paramsObj = action.params["params"] as? JsonObject
                val params = paramsObj?.toMap() ?: emptyMap()
                navigate(routeId, params)
            }
            "back" -> {
                val cur = nav.pop() ?: return
                enterRoute(cur.routeId, cur.params.mapValues { JsonPrimitive(it.value) })
            }
        }
    }

    private fun navigate(routeId: String, params: Map<String, JsonElement>) {
        nav.push(NavTarget(routeId, params.mapValues { (it.value as? JsonPrimitive)?.content ?: it.value.toString() }))
        enterRoute(routeId, params)
    }

    private fun enterRoute(routeId: String, params: Map<String, JsonElement>) {
        scope.launch {
            val screenId = routeToScreen[routeId] ?: error("Unknown routeId '${'$'}routeId'")
            val screen = screenById[screenId] ?: error("Unknown screenId '${'$'}screenId'")

            dataStore.clear()
            screen.dataSources.forEach { ds -> refreshDataSource(ds.id, screen, params) }
            publish(routeId, screen, params)
        }
    }

    private suspend fun refreshDataSource(dsId: String, screen: ScreenSpec? = null, params: Map<String, JsonElement> = currentParams()) {
        val sc = screen ?: currentScreen()
        val ds = sc.dataSources.firstOrNull { it.id == dsId } ?: return

        val ctx = createBindingContext(params)
        val resolved = BindingResolver.resolveStringOrJson(ds.path, ctx)

        when (ds.type) {
            "asset" -> {
                val path = (resolved as? JsonPrimitive)?.content ?: return
                val jsonEl = assetSource.load(path)
                dataStore[ds.id] = jsonEl
            }
            "http.getJson" -> {
                val url = (resolved as? JsonPrimitive)?.content ?: return
                val client = httpClient ?: error("DataSource '${'$'}{ds.id}' requires httpClient")
                val bytes = client.getBytes(url = url, config = networkConfig)
                dataStore[ds.id] = json.parseToJsonElement(bytes.decodeToString())
            }
            else -> error("Unknown dataSource type '${'$'}{ds.type}'")
        }
    }

    private fun currentScreen(): ScreenSpec = _snapshot.value?.screen ?: run {
        val routeId = nav.current().routeId
        val screenId = routeToScreen[routeId] ?: error("Unknown routeId '${'$'}routeId'")
        screenById[screenId] ?: error("Unknown screenId '${'$'}screenId'")
    }

    private fun currentParams(): Map<String, JsonElement> = _snapshot.value?.params ?: emptyMap()

    private fun createBindingContext(params: Map<String, JsonElement> = currentParams()): BindingContext {
        val configMap = mutableMapOf<String, JsonElement>()
        
        // Convert feature config to binding context format
        envelope.payload.config?.let { featureConfig ->
            // Add strings
            featureConfig.strings.entries.forEach { (key, value) ->
                if (configMap["strings"] == null) {
                    configMap["strings"] = JsonObject(emptyMap())
                }
                val stringsObj = (configMap["strings"] as? JsonObject)?.toMutableMap() ?: mutableMapOf()
                stringsObj[key] = JsonPrimitive(value)
                configMap["strings"] = JsonObject(stringsObj)
            }
            
            // Add theme (as JSON object)
            featureConfig.theme?.let { theme ->
                val themeMap = mutableMapOf<String, JsonElement>()
                theme.primaryColor?.let { themeMap["primaryColor"] = JsonPrimitive(it) }
                theme.secondaryColor?.let { themeMap["secondaryColor"] = JsonPrimitive(it) }
                theme.backgroundColor?.let { themeMap["backgroundColor"] = JsonPrimitive(it) }
                theme.surfaceColor?.let { themeMap["surfaceColor"] = JsonPrimitive(it) }
                if (themeMap.isNotEmpty()) {
                    configMap["theme"] = JsonObject(themeMap)
                }
            }
            
            // Add styles (as JSON object)
            featureConfig.styles.entries.forEach { (styleName, style) ->
                if (configMap["styles"] == null) {
                    configMap["styles"] = JsonObject(emptyMap())
                }
                val stylesObj = (configMap["styles"] as? JsonObject)?.toMutableMap() ?: mutableMapOf()
                val styleMap = mutableMapOf<String, JsonElement>()
                style.fontSize?.let { styleMap["fontSize"] = JsonPrimitive(it) }
                style.fontWeight?.let { styleMap["fontWeight"] = JsonPrimitive(it) }
                style.color?.let { styleMap["color"] = JsonPrimitive(it) }
                style.padding?.let { styleMap["padding"] = JsonPrimitive(it) }
                style.elevation?.let { styleMap["elevation"] = JsonPrimitive(it) }
                if (styleMap.isNotEmpty()) {
                    stylesObj[styleName] = JsonObject(styleMap)
                }
                configMap["styles"] = JsonObject(stylesObj)
            }
        }
        
        return BindingContext(
            state = engineState.state.value,
            params = params,
            data = dataStore,
            config = configMap
        )
    }

    private fun publish(routeId: String = nav.current().routeId, screen: ScreenSpec = currentScreen(), params: Map<String, JsonElement> = currentParams()) {
        _snapshot.value = EngineSnapshot(
            routeId = routeId,
            screen = screen,
            params = params,
            state = engineState.state.value,
            data = dataStore.toMap()
        )
    }
}
