package dev.deftu.screencapper

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

// The one place the dispatchers are picked, so the rule has nowhere left to inject them from
@Suppress("InjectDispatcher")
internal object AppDispatchers {
    val io: CoroutineDispatcher = Dispatchers.IO
    val default: CoroutineDispatcher = Dispatchers.Default
}
