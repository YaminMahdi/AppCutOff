package com.mlab.cutoff.model

data class App(
    val name: String,
    val packageName: String,
    val isEnabled: Boolean
) {

    override fun hashCode(): Int {
        var result = isEnabled.hashCode()
        result = 31 * result + name.hashCode()
        result = 31 * result + packageName.hashCode()
        return result
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as App

        if (isEnabled != other.isEnabled) return false
        if (name != other.name) return false
        if (packageName != other.packageName) return false

        return true
    }
}