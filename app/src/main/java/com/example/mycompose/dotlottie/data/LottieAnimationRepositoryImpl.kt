package com.example.mycompose.dotlottie.data

import kotlinx.coroutines.flow.Flow

class LottieAnimationRepositoryImpl(
    private val lottieAnimationDao: LottieAnimationDao,
    private val lottieAnimationRao: LottieAnimationRao
) : LottieAnimationRepository {

    override val animationsStream: Flow<List<LottieAnimation>> = lottieAnimationDao.getAll()

    override suspend fun saveAnimations(animations: List<LottieAnimation>) = lottieAnimationDao.insert(*animations.toTypedArray())

    override suspend fun getAnimationById(id: Long): LottieAnimation? = lottieAnimationDao.getById(id)

    override suspend fun startAnimation(animation: LottieAnimation) {
        lottieAnimationDao.update(animation.copy(playing = true))
    }

    override suspend fun stopAnimation(animation: LottieAnimation) {
        lottieAnimationDao.update(animation.copy(playing = false))
    }

    override suspend fun clear() = lottieAnimationDao.deleteAll()

    override suspend fun getRemoteData() = lottieAnimationRao.getAll()

}