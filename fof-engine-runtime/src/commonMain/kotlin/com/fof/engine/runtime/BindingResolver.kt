package com.fof.engine.runtime

import kotlinx.serialization.json.*

/**
 * Very small binding resolver:
 *  - literal strings stay literal
 *  - if a string contains ${...} it will be replaced (string interpolation)
 *  - if a string is exactly ${...} it returns the JSON value directly
 *
 * Supported roots:
 *  - state.<key>
 *  - params.<key>
 *  - data.<sourceId>.<path...>
 *  - item.<path...>
 *  - config.<section>.<path...>  (e.g., config.strings.keyName)
 *
 * Path supports: dots and [index] like meals[0].strMeal
 */
object BindingResolver {
//    private val full = Regex("^\$\{([^}]+)}$")
//    private val any = Regex("\$\{([^}]+)}")

    private val full = Regex("^\\$\\{([^}]+)\\}$")
    private val any = Regex("\\$\\{([^}]+)\\}")


    fun resolveStringOrJson(value: String, ctx: BindingContext): JsonElement {
        val m = full.matchEntire(value.trim())
        if (m != null) {
            val expr = m.groupValues[1].trim()
            return resolveExpr(expr, ctx) ?: JsonNull
        }
        // interpolate as string
        val replaced = any.replace(value) { mr ->
            val expr = mr.groupValues[1].trim()
            val resolved = resolveExpr(expr, ctx)
            when (resolved) {
                is JsonPrimitive -> resolved.contentOrNull ?: resolved.toString()
                is JsonNull, null -> ""
                else -> resolved.toString()
            }
        }
        return JsonPrimitive(replaced)
    }

    fun resolveJson(elem: JsonElement, ctx: BindingContext): JsonElement = when (elem) {
        is JsonPrimitive -> if (elem.isString) resolveStringOrJson(elem.content, ctx) else elem
        is JsonObject -> JsonObject(elem.mapValues { resolveJson(it.value, ctx) })
        is JsonArray -> JsonArray(elem.map { resolveJson(it, ctx) })
        else -> elem
    }

    private fun resolveExpr(expr: String, ctx: BindingContext): JsonElement? {
        val parts = expr.split('.', limit = 2)
        if (parts.isEmpty()) return null
        val root = parts[0]
        val rest = parts.getOrNull(1)
        return when (root) {
            "state" -> rest?.let { getByPath(ctx.state[it]?.let { v -> v } ?: JsonNull, "") } ?: JsonNull
            "params" -> rest?.let { ctx.params[it] } ?: JsonNull
            "data" -> if (rest == null) JsonNull else {
                val sub = rest.split('.', limit = 2)
                val ds = sub[0]
                val path = sub.getOrNull(1) ?: ""
                val base = ctx.data[ds] ?: JsonNull
                getByPath(base, path)
            }
            "item" -> {
                val base = ctx.item ?: JsonNull
                getByPath(base, rest ?: "")
            }
            "config" -> if (rest == null) JsonNull else {
                val sub = rest.split('.', limit = 2)
                val section = sub[0]
                val path = sub.getOrNull(1) ?: ""
                val base = ctx.config[section] ?: JsonNull
                getByPath(base, path)
            }
            else -> null
        }
    }

    private fun getByPath(base: JsonElement, path: String): JsonElement {
        if (path.isBlank()) return base
        var cur: JsonElement = base
        val tokens = tokenize(path)
        for (t in tokens) {
            cur = when (t) {
                is Token.Key -> (cur as? JsonObject)?.get(t.name) ?: JsonNull
                is Token.Index -> (cur as? JsonArray)?.getOrNull(t.i) ?: JsonNull
            }
        }
        return cur
    }

    private sealed class Token {
        data class Key(val name: String) : Token()
        data class Index(val i: Int) : Token()
    }

    private fun tokenize(path: String): List<Token> {
        val out = mutableListOf<Token>()
        var i = 0
        while (i < path.length) {
            if (path[i] == '[') {
                val end = path.indexOf(']', startIndex = i + 1)
                if (end == -1) break
                val n = path.substring(i + 1, end).trim().toIntOrNull()
                if (n != null) out += Token.Index(n)
                i = end + 1
                if (i < path.length && path[i] == '.') i++
                continue
            }
            val nextDot = path.indexOf('.', startIndex = i).let { if (it == -1) path.length else it }
            val seg = path.substring(i, nextDot)
            val b = seg.indexOf('[')
            if (b == -1) {
                out += Token.Key(seg)
            } else {
                val key = seg.substring(0, b)
                if (key.isNotBlank()) out += Token.Key(key)
                var s = b
                while (s < seg.length && seg[s] == '[') {
                    val e = seg.indexOf(']', startIndex = s + 1)
                    if (e == -1) break
                    val n = seg.substring(s + 1, e).trim().toIntOrNull()
                    if (n != null) out += Token.Index(n)
                    s = e + 1
                }
            }
            i = nextDot + 1
        }
        return out
    }
}
