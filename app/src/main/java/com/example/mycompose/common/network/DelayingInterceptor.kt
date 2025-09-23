package com.example.mycompose.common.network

import coil.intercept.Interceptor
import coil.request.ImageResult
import kotlinx.coroutines.delay

class DelayingInterceptor(private val delayMillis: Long) : Interceptor {

    override suspend fun intercept(chain: Interceptor.Chain): ImageResult {
        // Suspend the coroutine for the specified delay.
        delay(delayMillis)

        // Continue the image loading process after the delay.
        return chain.proceed(chain.request)
    }
}
