package com.example.mycompose.dotlottie.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lottie_animation")
data class LottieAnimation(
    @PrimaryKey(autoGenerate = true)
    val id: Long,
    val source: String,
    val sourceType: SourceType,
    val playing: Boolean = false
)

enum class SourceType {
    Url, Asset, Json, Data
}