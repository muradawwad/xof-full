package com.fof.renderer.compose

import com.fof.engine.runtime.BindingContext
import com.fof.engine.spec.ActionSpec
import com.fof.engine.spec.NodeSpec
import com.fof.renderer.compose.config.RendererConfig
import com.fof.renderer.compose.config.defaultRendererConfig

data class RenderContext(
    val binding: BindingContext,
    val onAction: (ActionSpec, BindingContext) -> Unit,
    val onImpression: (NodeSpec) -> Unit = {},
    val config: RendererConfig = defaultRendererConfig()
)
