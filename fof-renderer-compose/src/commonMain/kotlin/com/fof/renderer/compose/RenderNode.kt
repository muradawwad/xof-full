package com.fof.renderer.compose

import androidx.compose.runtime.Composable
import com.fof.engine.spec.NodeSpec

@Composable
fun RenderNode(node: NodeSpec, ctx: RenderContext) {
    val renderer = ComponentRegistry.resolve(node.type)
    if (renderer != null) {
        renderer(node, ctx)
    } else {
        DefaultRenderers.Unknown(node, ctx)
    }
}