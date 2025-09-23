package com.example.mycompose.common.network

import coil.ImageLoader
import coil.fetch.FetchResult
import coil.fetch.Fetcher
import coil.request.Options
import kotlinx.coroutines.delay

/**
 * A more complex approach to delaying image loading, so it isn't recommended
 */
class DelayingFetcher(
    private val delegate: Fetcher,
    private val delayMillis: Long
) : Fetcher {

    override suspend fun fetch(): FetchResult? {
        delay(delayMillis) // Introduce the delay here
        return delegate.fetch()
    }

    class Factory(private val delayMillis: Long) : Fetcher.Factory<Any> {
        override fun create(data: Any, options: Options, imageLoader: ImageLoader): Fetcher? {
            val delegatePair = imageLoader.components.newFetcher(data, options, imageLoader, 1)
            return if (delegatePair != null) DelayingFetcher(delegatePair.first, delayMillis) else null
        }
    }
}
