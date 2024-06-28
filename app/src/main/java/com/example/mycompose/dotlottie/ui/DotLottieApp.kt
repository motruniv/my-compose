package com.example.mycompose.dotlottie.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mycompose.dotlottie.ui.home.HomeScreen
import com.example.mycompose.dotlottie.ui.home.HomeViewModel

@Composable
fun DotLottieApp(
    viewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    HomeScreen(modifier = Modifier.fillMaxSize())
}