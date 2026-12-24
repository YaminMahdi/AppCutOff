package com.mlab.cutoff.model

data class App(
    val name: String,
    val packageName: String,
    val isEnabled: Boolean,
    val isSystem: Boolean = false
)
