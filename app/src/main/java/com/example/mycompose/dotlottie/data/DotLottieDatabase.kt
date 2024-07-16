package com.example.mycompose.dotlottie.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [LottieAnimation::class], version = 1)
abstract class DotLottieDatabase : RoomDatabase() {
    abstract fun lottieAnimationDao(): LottieAnimationDao

    companion object {
        @Volatile
        private var INSTANCE: DotLottieDatabase? = null

        fun getDatabase(context: Context): DotLottieDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context,
                    DotLottieDatabase::class.java,
                    "dotlottie_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also {
                        INSTANCE = it
                    }
            }
        }
    }
}
