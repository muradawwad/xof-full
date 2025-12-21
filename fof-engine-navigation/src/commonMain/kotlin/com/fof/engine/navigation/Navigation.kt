package com.fof.engine.navigation

data class NavTarget(val routeId: String, val params: Map<String, String> = emptyMap())

data class RouteDef(
    val id: String,
    val pathPattern: String,
    val deepLinks: List<String> = emptyList()
)

class NavStack(initial: NavTarget) {
    private val stack = ArrayDeque<NavTarget>().apply { addLast(initial) }

    fun current(): NavTarget = stack.last()
    fun push(target: NavTarget) { stack.addLast(target) }
    fun pop(): NavTarget? {
        if (stack.size <= 1) return null
        stack.removeLast()
        return stack.last()
    }
    fun asList(): List<NavTarget> = stack.toList()
}
