package com.example.mycompose.dotlottie.ui.home

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.BottomSheetScaffoldState
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dotlottie.dlplayer.Mode
import com.example.mycompose.LOG_TAG
import com.example.mycompose.R
import com.example.mycompose.dotlottie.data.LottieAnimation
import com.example.mycompose.dotlottie.data.SourceType
import com.example.mycompose.dotlottie.ui.AppViewModelProvider
import com.example.mycompose.ui.theme.MyComposeTheme
import com.example.mycompose.utils.previewStub
import com.lottiefiles.dotlottie.core.compose.runtime.DotLottieController
import com.lottiefiles.dotlottie.core.compose.ui.DotLottieAnimation
import com.lottiefiles.dotlottie.core.util.DotLottieEventListener
import com.lottiefiles.dotlottie.core.util.DotLottieSource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimationBottomSheet(
    sheetScaffoldState: BottomSheetScaffoldState,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory),
    content: @Composable () -> Unit
) {
    val animations by viewModel.animationsStream.collectAsState(emptyList())
    viewModel.syncWithRemoteData()

    BottomSheetScaffold(
        modifier = modifier,
        scaffoldState = sheetScaffoldState,
        sheetContent = {
            BottomSheetContent(animations, viewModel::startAnimation, viewModel::stopAnimation)
        }
    ) {
        content()
    }
}

@Composable
private fun BottomSheetContent(
    animations: List<LottieAnimation>,
    onStart: (LottieAnimation) -> Unit,
    onStop: (LottieAnimation) -> Unit
) {
    Column(modifier = Modifier.padding(bottom = dimensionResource(R.dimen.padding_medium))) {
        SheetHeader()
        SheetForm(animations, onStart = onStart, onStop = onStop)
    }
}

@Composable
fun SheetHeader(modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_small)),
            text = stringResource(R.string.test_animations),
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
        )

        Divider()
    }
}

@Composable
private fun SheetForm(
    animations: List<LottieAnimation>,
    modifier: Modifier = Modifier,
    onStart: (LottieAnimation) -> Unit,
    onStop: (LottieAnimation) -> Unit
) {
    val controllerList = mutableListOf<DotLottieController>()

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(vertical = dimensionResource(R.dimen.padding_small)),
        horizontalArrangement = Arrangement.Center
    ) {
        items(items = animations) { animation ->
            controllerList.add(remember { DotLottieController() })
            AnimationWithControls(animation, controllerList.last(), onStart, onStop)
        }
    }
}

@SuppressLint("UnrememberedMutableState")
@Composable
private fun AnimationWithControls(
    animation: LottieAnimation,
    dotLottieController: DotLottieController,
    onStart: (LottieAnimation) -> Unit,
    onStop: (LottieAnimation) -> Unit
) {
    Log.i(LOG_TAG, "AnimationWithControls: $animation")

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        LottieAnimationView(animation, dotLottieController)

        // Do not use the remember() function, because the initial value for the "playing" variable
        // is obtained from the DB, which should always contain the current value.
        // Also, we don't need to use the mutableStateOf() function, because the corresponding data
        // from the DB is obtained using the collectAsState() function.
        var playing = animation.playing

        Button(onClick = {
            playing = !playing

            if (playing) {
                onStart(animation)
                dotLottieController.play()
            } else {
                onStop(animation)
                dotLottieController.pause()
            }
        }) {
            val buttonTextRes = if (playing) R.string.stop else R.string.start
            Text(text = stringResource(buttonTextRes))
        }
    }
}

@Composable
private fun LottieAnimationView(
    animation: LottieAnimation,
    dotLottieController: DotLottieController
) {
    if (previewStub()) return
    Log.i(LOG_TAG, "LottieAnimationView: $animation")

    DotLottieAnimation(
        source = when (animation.sourceType) {
            SourceType.Url -> DotLottieSource.Url(animation.source)
            SourceType.Asset -> DotLottieSource.Asset(animation.source)
            SourceType.Json -> DotLottieSource.Json(animation.source)
            SourceType.Data -> throw IllegalArgumentException("The 'Data' source type is not supported")
        },
        autoplay = false,
        loop = true,
        speed = 1f,
        useFrameInterpolation = false,
        playMode = Mode.FORWARD,
        eventListeners = arrayListOf(createDotLottieEventListener(animation, dotLottieController)),
        controller = dotLottieController
    )
}

fun createDotLottieEventListener(
    animation: LottieAnimation,
    dotLottieController: DotLottieController
) = object : DotLottieEventListener {
    override fun onLoad() {
        Log.i(LOG_TAG, "onLoad: $animation")

        if (animation.playing) {
            dotLottieController.play()
        } else {
            dotLottieController.pause()
        }
    }
}

@Preview
@Composable
fun BottomSheetContentPreview() {
    MyComposeTheme {
        val dummyAnimations = listOf(
            LottieAnimation(1, "https://amazonaws.com/piggy.lottie", SourceType.Url),
            LottieAnimation(2, "polite_chicky.json", SourceType.Asset)
        )

        BottomSheetContent(dummyAnimations, {}, {})
    }
}
