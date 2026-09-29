package com.example.mycompose.android_snippets.navigation3.scenes.material

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.mycompose.android_snippets.navigation3.ContentBlue
import com.example.mycompose.android_snippets.navigation3.ContentGreen
import com.example.mycompose.android_snippets.navigation3.ContentRed
import com.example.mycompose.android_snippets.navigation3.ContentYellow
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
    val listDetailStrategy = rememberListDetailSceneStrategy<NavKey>()

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        sceneStrategies = listOf(listDetailStrategy),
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
            ) {
                ContentGreen("Profile")
            }
        }
    )
}

@ThemedPreviews
@Composable
fun MaterialScenesSnippetsPreview() {
    MyComposeTheme {
        MaterialScenesSnippets()
    }
}
