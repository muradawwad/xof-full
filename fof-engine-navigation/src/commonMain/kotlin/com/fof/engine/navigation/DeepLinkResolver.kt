package com.fof.engine.navigation

/**
 * Matches deep links like:
 *  fof://meal/52772
 *  fof://feature/meal/52772?foo=bar
 *
 * Pattern supports {param} placeholders.
 */
object DeepLinkResolver {

    fun resolve(url: String, routes: List<RouteDef>): NavTarget? {
        val (path, query) = splitQuery(url)
        val candidates = routes.flatMap { r -> r.deepLinks.map { it to r.id } }
        for ((pattern, routeId) in candidates) {
            val match = matchPattern(pattern, path) ?: continue
            val params = match.toMutableMap()
            params.putAll(query)
            return NavTarget(routeId, params)
        }
        return null
    }

    private fun splitQuery(url: String): Pair<String, Map<String, String>> {
        val idx = url.indexOf('?')
        if (idx == -1) return url to emptyMap()
        val base = url.substring(0, idx)
        val q = url.substring(idx + 1)
        val params = q.split('&').mapNotNull {
            val kv = it.split('=', limit = 2)
            if (kv.size == 2) kv[0] to decode(kv[1]) else null
        }.toMap()
        return base to params
    }

    private fun decode(s: String) = s.replace("+", " ").replace("%2F", "/")

    private fun matchPattern(pattern: String, actual: String): Map<String, String>? {
        val pSeg = pattern.trim().split('/').filter { it.isNotBlank() }
        val aSeg = actual.trim().split('/').filter { it.isNotBlank() }
        if (pSeg.size != aSeg.size) return null
        val params = mutableMapOf<String, String>()
        for (i in pSeg.indices) {
            val p = pSeg[i]
            val a = aSeg[i]
            if (p.startsWith("{") && p.endsWith("}")) {
                val key = p.substring(1, p.length - 1)
                params[key] = a
            } else if (p != a) return null
        }
        return params
    }
}
