package com.example.mycompose.dotlottie.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mycompose.dotlottie.ui.home.AnimationBottomSheet
import com.example.mycompose.dotlottie.ui.home.HomeScreen
import com.example.mycompose.dotlottie.ui.home.HomeViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DotLottieApp(
    viewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val bottomSheetScaffoldState = rememberBottomSheetScaffoldState(
        bottomSheetState = rememberStandardBottomSheetState(
            initialValue = SheetValue.Hidden,
            skipHiddenState = false,
        )
    )

    val scope = rememberCoroutineScope()

    AnimationBottomSheet(sheetScaffoldState = bottomSheetScaffoldState) {
        HomeScreen(
            modifier = Modifier.fillMaxSize(),
            onClick = {
                scope.launch {
                    if (bottomSheetScaffoldState.bottomSheetState.targetValue == SheetValue.Hidden) {
                        bottomSheetScaffoldState.bottomSheetState.expand()
                    } else {
                        bottomSheetScaffoldState.bottomSheetState.hide()
                    }
                }
            }
        )
    }
}