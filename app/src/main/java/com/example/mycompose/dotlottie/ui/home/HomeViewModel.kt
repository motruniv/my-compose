package com.example.mycompose.dotlottie.ui.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mycompose.LOG_TAG
import com.example.mycompose.dotlottie.data.LottieAnimation
import com.example.mycompose.dotlottie.data.LottieAnimationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class HomeViewModel(private val lottieAnimationRepository: LottieAnimationRepository) : ViewModel() {

    val animationsStream: Flow<List<LottieAnimation>> = lottieAnimationRepository.animationsStream

    fun syncWithRemoteData() = viewModelScope.launch {
        Log.i(LOG_TAG, "syncWithRemoteData()")

        val remoteData = lottieAnimationRepository.getRemoteData()
        val syncedAnimations = mutableListOf<LottieAnimation>()

        for (remoteAnimation in remoteData) {
            val localAnimation = lottieAnimationRepository.getAnimationById(remoteAnimation.id)

            if (localAnimation != null && localAnimation.playing != remoteAnimation.playing) {
                syncedAnimations.add(remoteAnimation.copy(playing = localAnimation.playing))
            } else {
                syncedAnimations.add(remoteAnimation)
            }
        }

        lottieAnimationRepository.clear()
        lottieAnimationRepository.saveAnimations(syncedAnimations)
    }

    fun startAnimation(animation: LottieAnimation) = viewModelScope.launch {
        lottieAnimationRepository.startAnimation(animation)
    }

    fun stopAnimation(animation: LottieAnimation) = viewModelScope.launch {
        lottieAnimationRepository.stopAnimation(animation)
    }

}
