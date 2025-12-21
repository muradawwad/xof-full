package com.fof.renderer.compose

import com.fof.engine.runtime.BindingContext
import com.fof.engine.spec.ActionSpec
import com.fof.engine.spec.NodeSpec

data class RenderContext(
    val binding: BindingContext,
    val onAction: (ActionSpec, BindingContext) -> Unit,
    val onImpression: (NodeSpec) -> Unit = {}
)
