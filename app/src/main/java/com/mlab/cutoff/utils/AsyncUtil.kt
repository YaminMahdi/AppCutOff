package com.mlab.cutoff.utils

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

suspend fun <T, R> Iterable<T>.mapAsync(action: suspend CoroutineScope.(T) -> R): List<R> {
    return coroutineScope {
        this@mapAsync.map {
            async {
                action(it)
            }
        }.awaitAll()
    }
}