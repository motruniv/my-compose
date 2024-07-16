package com.example.mycompose.dotlottie.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LottieAnimationDao {

    @Query("SELECT COUNT(*) FROM lottie_animation")
    suspend fun count(): Int

    @Query("SELECT NOT EXISTS (SELECT * FROM lottie_animation)")
    suspend fun isEmpty(): Boolean

    @Query("SELECT * FROM lottie_animation WHERE id = :id")
    suspend fun getById(id: Long): LottieAnimation?

    @Query("SELECT * FROM lottie_animation")
    fun getAll(): Flow<List<LottieAnimation>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vararg lottieAnimations: LottieAnimation)

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun update(vararg lottieAnimations: LottieAnimation)

    @Delete
    suspend fun delete(vararg lottieAnimations: LottieAnimation)

    @Query("DELETE FROM lottie_animation WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM lottie_animation")
    suspend fun deleteAll()

}