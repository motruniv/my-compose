package com.example.mycompose.dotlottie.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.BottomSheetScaffoldState
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.dotlottie.dlplayer.Mode
import com.example.mycompose.R
import com.example.mycompose.ui.theme.MyComposeTheme
import com.example.mycompose.utils.previewStub
import com.lottiefiles.dotlottie.core.compose.runtime.DotLottieController
import com.lottiefiles.dotlottie.core.compose.ui.DotLottieAnimation
import com.lottiefiles.dotlottie.core.util.DotLottieSource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimationBottomSheet(
    sheetScaffoldState: BottomSheetScaffoldState,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    BottomSheetScaffold(
        modifier = modifier,
        scaffoldState = sheetScaffoldState,
        sheetContent = {
            BottomSheetContent()
        }
    ) {
        content()
    }
}

@Composable
private fun BottomSheetContent() {
    Column(modifier = Modifier.padding(bottom = dimensionResource(R.dimen.padding_medium))) {
        SheetHeader()
        SheetForm()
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
private fun SheetForm(modifier: Modifier = Modifier) {
    val dotLottieController = remember { DotLottieController() }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        AnimationWithControls(dotLottieController)
    }
}

@Composable
private fun AnimationWithControls(dotLottieController: DotLottieController) {
    var playing by remember { mutableStateOf(dotLottieController.isPlaying) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        LottieAnimationView(dotLottieController)

        Button(onClick = {
            playing = !playing

            if (playing) {
                dotLottieController.play()
            } else {
                dotLottieController.pause()
            }
        }) {
            val buttonTextRes = if (playing) R.string.stop else R.string.start
            Text(text = stringResource(buttonTextRes))
        }
    }
}

@Composable
private fun LottieAnimationView(dotLottieController: DotLottieController) {
    if (previewStub()) return

    DotLottieAnimation(
        source = DotLottieSource.Url("https://lottiefiles-mobile-templates.s3.amazonaws.com/ar-stickers/swag_sticker_piggy.lottie"), // from url .lottie / .json
//        source = DotLottieSource.Asset("polite_chicky.json"), // from asset .lottie / .json
//        source = DotLottieSource.Json("{"v":"4.8.0","meta":{"g":"LottieFiles .........."), // lottie json string
//        source = DotLottieSource.Data(ByteArray), // dotLottie data as ByteArray
        autoplay = false,
        loop = true,
        speed = 1f,
        useFrameInterpolation = false,
        playMode = Mode.FORWARD,
        controller = dotLottieController
    )
}

@Preview
@Composable
fun BottomSheetContentPreview() {
    MyComposeTheme {
        BottomSheetContent()
    }
}
