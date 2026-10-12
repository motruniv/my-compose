package com.example.mycompose.android_snippets.navigation3.scenes.material

import androidx.activity.compose.BackHandler
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.NavMetadataKey
import androidx.navigation3.runtime.contains
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.metadata
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.runtime.result.LocalResultEventBus
import androidx.navigation3.runtime.result.ResultEffect
import androidx.navigation3.runtime.result.rememberResultEventBusNavEntryDecorator
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneDecoratorStrategy
import androidx.navigation3.scene.SceneDecoratorStrategyScope
import androidx.navigation3.ui.NavDisplay
import com.example.mycompose.android_snippets.navigation3.ContentBlue
import com.example.mycompose.android_snippets.navigation3.ContentGreen
import com.example.mycompose.android_snippets.navigation3.ContentRed
import com.example.mycompose.android_snippets.navigation3.ContentYellow
import com.example.mycompose.common.core.logt
import com.example.mycompose.common.ui.utils.ThemedPreviews
import com.example.mycompose.component_research.ui.home_screen.ColumnSpacer
import com.example.mycompose.ui.app_theme.MyComposeTheme
import kotlinx.serialization.Serializable

@Serializable
object ProductList : NavKey

@Serializable
data class ProductDetail(val id: String) : NavKey

@Serializable
data class Profile(val name: String) : NavKey

@Composable
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
fun MaterialScenesSnippets() {
    val backStack = rememberNavBackStack(ProductList)
    val saveableStateDecorator = rememberSaveableStateHolderNavEntryDecorator<NavKey>()
    val loggingDecorator = remember { LoggingNavEntryDecorator<NavKey>() }
    val listDetailStrategy = rememberListDetailSceneStrategy<NavKey>()

    val enterAnim = slideInHorizontally(initialOffsetX = { it }) + fadeIn()
    val exitAnim = slideOutHorizontally(targetOffsetX = { -it }) + fadeOut()

    val popEnterAnim = slideInHorizontally(initialOffsetX = { -it }) + fadeIn()
    val popExitAnim = slideOutHorizontally(targetOffsetX = { it }) + fadeOut()

    SharedTransitionLayout {
        NavDisplay(
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            entryDecorators = listOf(
                saveableStateDecorator,
                loggingDecorator,
                rememberResultEventBusNavEntryDecorator()
            ),
            sceneStrategies = listOf(listDetailStrategy),
            sceneDecoratorStrategies = listOf(CustomSceneDecoratorStrategy()),
            sharedTransitionScope = this,
            transitionSpec = { enterAnim togetherWith exitAnim },
            popTransitionSpec = { popEnterAnim togetherWith popExitAnim },
            predictivePopTransitionSpec = { popEnterAnim togetherWith popExitAnim },
            entryProvider = entryProvider {
                entry<ProductList>(
                    metadata = ListDetailSceneStrategy.listPane(
                        detailPlaceholder = {
                            ContentYellow("Choose a product from the list")
                        }
                    )
                ) {
                    ContentRed("Welcome to Nav3") {
                        Button(onClick = {
                            backStack.add(ProductDetail("ABC"))
                        }) {
                            Text("View product")
                        }
                    }
                }

                entry<ProductDetail>(
                    metadata = ListDetailSceneStrategy.detailPane()
                ) { product ->
                    val viewModel: MaterialScenesSnippetsViewModel = viewModel()

                    ResultEffect<Profile> { profile ->
                        viewModel.updateProfile(profile)
                    }

                    ProductDetailScreen(
                        product = product,
                        profile = viewModel.profile,
                        onViewProfile = { backStack.add(viewModel.profile) }
                    )
                }

                entry<Profile>(
                    metadata = ListDetailSceneStrategy.extraPane()
                        .plus(CustomSceneDecoratorStrategy.borderDecorator())
                ) { profile ->
                    val resultBus = LocalResultEventBus.current

                    ProfileScreen(
                        profile,
                        onSubmit = { profile ->
                            resultBus.sendResult<Profile>(result = profile)
                            backStack.removeLastOrNull()
                        }
                    )
                }
            }
        )
    }
}

@Composable
private fun ProductDetailScreen(
    product: ProductDetail,
    profile: Profile,
    onViewProfile: () -> Unit
) {
    ContentBlue("Product ${product.id}") {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Profile name: ${profile.name}")
            ColumnSpacer()

            Button(onClick = onViewProfile) {
                Text("View profile")
            }
        }
    }
}

@Composable
private fun ProfileScreen(
    profile: Profile,
    onSubmit: (Profile) -> Unit
) {
    val focusManager = LocalFocusManager.current

    // Avoid automatic focus for input fields when opening the screen
    LaunchedEffect(Unit) {
        focusManager.clearFocus()
    }

    val profileNameState = rememberTextFieldState(profile.name)

    fun exit() {
        val updatedProfile = Profile(profileNameState.text.toString())
        onSubmit(updatedProfile)
    }

    BackHandler {
        exit()
    }

    ContentGreen("Profile") {
        OutlinedTextField(
            state = profileNameState,
            label = { Text("Name") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
        )

        ColumnSpacer()

        Button(onClick = {
            exit()
        }) {
            Text("Submit")
        }
    }
}

class LoggingNavEntryDecorator<T : Any> : NavEntryDecorator<T>(
    decorate = { entry ->
        logt("LoggingNavEntryDecorator: entry with ${entry.contentKey} entered composition and was decorated")
        entry.Content()
    },
    onPop = { contentKey -> logt("LoggingNavEntryDecorator: entry with $contentKey was popped") }
)

class CustomSceneDecoratorStrategy<T : Any> : SceneDecoratorStrategy<T> {

    override fun SceneDecoratorStrategyScope<T>.decorateScene(scene: Scene<T>): Scene<T> {
        return if (shouldDecorate(scene)) {
            DecoratingScene(scene)
        } else {
            scene
        }
    }

    /**
     * Determines if the scene should be decorated based on scene.metadata, scene.entries.metadata,
     * or any other relevant state.
     */
    private fun shouldDecorate(scene: Scene<T>): Boolean {
        return scene.metadata.contains(BorderDecoratorKey)
//        return scene.entries.lastOrNull()?.metadata?.contains(BorderDecoratorKey) ?: false
    }

    object BorderDecoratorKey : NavMetadataKey<Boolean>

    companion object {

        /**
         * Helper function to add metadata to a NavEntry indicating it can be processed by
         * the border decorator.
         */
        fun borderDecorator() = metadata {
            put(BorderDecoratorKey, true)
        }
    }
}

data class DecoratingScene<T : Any>(val scene: Scene<T>) : Scene<T> by scene {

    override val key = scene::class to scene.key

    override val content = @Composable {
        Box(
            modifier = Modifier
                .border(
                    width = 2.dp,
                    color = MaterialTheme.colorScheme.primary,
                )
        ) {
            scene.content()
        }
    }
}

@ThemedPreviews
@Composable
fun MaterialScenesSnippetsPreview() {
    MyComposeTheme {
        MaterialScenesSnippets()
    }
}

@ThemedPreviews
@Composable
fun ProductDetailScreenPreview() {
    MyComposeTheme {
        ProductDetailScreen(
            product = ProductDetail("Prod 1"),
            profile = Profile("ProfileName"),
            onViewProfile = {}
        )
    }
}

@ThemedPreviews
@Composable
fun ProfileScreenPreview() {
    MyComposeTheme {
        ProfileScreen(
            profile = Profile("ProfileName"),
            onSubmit = {}
        )
    }
}
