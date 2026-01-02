/*
 * Copyright (C) 2023 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.example.mycompose

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.decode.SvgDecoder
import com.example.mycompose.common.network.DelayingInterceptor

/*
 * Custom app entry point for manual dependency injection
 */
class MyComposeApplication : Application(), ImageLoaderFactory {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()

        // Adds the coroutine name to the thread name in Logcat. Use this only in debug mode.
        System.setProperty("kotlinx.coroutines.debug", "on")

        container = AppDataContainer(this)
    }

    @Suppress("KotlinConstantConditions")
    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .components {
                if (ALLOW_SVG_LOADING) add(SvgDecoder.Factory())
                if (IMAGE_LOADING_DELAY > 0) add(DelayingInterceptor(IMAGE_LOADING_DELAY))
            }
            .build()
    }
}
