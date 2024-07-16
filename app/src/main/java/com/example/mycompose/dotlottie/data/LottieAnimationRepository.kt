package com.example.mycompose.dotlottie.data

import kotlinx.coroutines.flow.Flow

interface LottieAnimationRepository {
    val animationsStream: Flow<List<LottieAnimation>>

    suspend fun saveAnimations(animations: List<LottieAnimation>)
    suspend fun getAnimationById(id: Long): LottieAnimation?
    suspend fun startAnimation(animation: LottieAnimation)
    suspend fun stopAnimation(animation: LottieAnimation)
    suspend fun clear()

    suspend fun getRemoteData(): List<LottieAnimation>
}