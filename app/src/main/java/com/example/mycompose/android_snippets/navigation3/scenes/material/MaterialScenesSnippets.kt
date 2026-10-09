package com.example.mycompose.android_snippets.navigation3.scenes.material

import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.NavMetadataKey
import androidx.navigation3.runtime.contains
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.metadata
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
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
import com.example.mycompose.ui.app_theme.MyComposeTheme
import kotlinx.serialization.Serializable

@Serializable
object ProductList : NavKey

@Serializable
data class ProductDetail(val id: String) : NavKey

@Serializable
data object Profile : NavKey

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
                loggingDecorator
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
                    ContentBlue("Product ${product.id}") {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Button(onClick = {
                                backStack.add(Profile)
                            }) {
                                Text("View profile")
                            }
                        }
                    }
                }

                entry<Profile>(
                    metadata = ListDetailSceneStrategy.extraPane()
                        .plus(CustomSceneDecoratorStrategy.borderDecorator())
                ) {
                    ContentGreen("Profile")
                }
            }
        )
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
