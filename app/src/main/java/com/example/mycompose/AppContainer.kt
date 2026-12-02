package com.example.mycompose

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.dataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.example.bluromatic.data.BluromaticRepository
import com.example.bluromatic.data.WorkManagerBluromaticRepository
import com.example.dessertrelease.data.UserPreferencesRepository
import com.example.inventory.data.InventoryDatabase
import com.example.inventory.data.ItemsRepository
import com.example.inventory.data.OfflineItemsRepository
import com.example.juicetracker.data.AppDatabase
import com.example.juicetracker.data.JuiceRepository
import com.example.juicetracker.data.RoomJuiceRepository
import com.example.mycompose.dessertrelease.data.UserSettingsSerializer
import com.example.mycompose.dessertrelease.data.UserChoice
import com.example.mycompose.dessertrelease.data.UserChoiceRepository
import com.example.mycompose.dessertrelease.data.UserChoiceSerializer
import com.example.mycompose.dessertrelease.data.UserSettingsRepository
import com.example.mycompose.dotlottie.data.DotLottieDatabase
import com.example.mycompose.dotlottie.data.DotLottieRemote
import com.example.mycompose.dotlottie.data.LottieAnimationRepository
import com.example.mycompose.dotlottie.data.LottieAnimationRepositoryImpl
import com.example.mycompose.marsphotos.data.MarsPhotosRepository
import com.example.mycompose.marsphotos.data.MarsPhotosRetrofit
import com.example.mycompose.marsphotos.data.NetworkMarsPhotosRepository

private const val LAYOUT_PREFERENCE_NAME = "layout_preferences"
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = LAYOUT_PREFERENCE_NAME
)

private val Context.userSettingsDataStore: DataStore<UserSettings> by dataStore(
    fileName = "user_settings.pb",
    serializer = UserSettingsSerializer
)

private val Context.userChoiceDataStore: DataStore<UserChoice> by dataStore(
    fileName = "user_choice.json",
    serializer = UserChoiceSerializer
)

interface AppContainer {
    val marsPhotosRepository: MarsPhotosRepository
    val itemsRepository: ItemsRepository
    val userPreferencesRepository: UserPreferencesRepository
    val userSettingsRepository: UserSettingsRepository
    val userChoiceRepository: UserChoiceRepository
    val bluromaticRepository: BluromaticRepository
    val juiceRepository: JuiceRepository
    val lottieAnimationRepository: LottieAnimationRepository
}

class AppDataContainer(private val context: Context) : AppContainer {
    override val marsPhotosRepository: MarsPhotosRepository by lazy {
        NetworkMarsPhotosRepository(MarsPhotosRetrofit.retrofitService)
    }

    override val itemsRepository: ItemsRepository by lazy {
        OfflineItemsRepository(InventoryDatabase.getDatabase(context).itemDao())
    }

    override val userPreferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(context.dataStore)
    }

    override val userSettingsRepository: UserSettingsRepository by lazy {
        UserSettingsRepository(context.userSettingsDataStore)
    }

    override val userChoiceRepository: UserChoiceRepository by lazy {
        UserChoiceRepository(context.userChoiceDataStore)
    }

    override val bluromaticRepository by lazy {
        WorkManagerBluromaticRepository(context)
    }

    override val juiceRepository: JuiceRepository by lazy {
        RoomJuiceRepository(AppDatabase.getDatabase(context).juiceDao())
    }

    override val lottieAnimationRepository: LottieAnimationRepository by lazy {
        LottieAnimationRepositoryImpl(
            DotLottieDatabase.getDatabase(context).lottieAnimationDao(),
            DotLottieRemote.lottieAnimationRao()
        )
    }
}