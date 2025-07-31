package com.example.mycompose.dotlottie.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.Scaffold
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.CaretProperties
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dotlottie.dlplayer.Mode
import com.example.mycompose.R
import com.example.mycompose.ui.theme.MyComposeTheme
import com.lottiefiles.dotlottie.core.compose.ui.DotLottieAnimation
import com.lottiefiles.dotlottie.core.util.DotLottieSource

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Scaffold(
        topBar = { DotLottieTopAppBar() },
        modifier = modifier
    ) { contentPadding ->
        Column(
            modifier
                .padding(contentPadding)
                .background(Color.Gray)
        ) {
            TopImageWithBgAnimation(
                Modifier
                    .align(Alignment.CenterHorizontally)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = rememberRipple(color = Color.Gray) // According to https://stackoverflow.com/questions/69000799/android-compose-change-tap-color
                    ) { onClick() }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DotLottieTopAppBar(modifier: Modifier = Modifier) {
    CenterAlignedTopAppBar(
        modifier = modifier,
        title = {
            Text(
                text = stringResource(R.string.dotlottie_animation_app_name),
                modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_medium)),
                fontWeight = FontWeight.Bold
            )
        }
    )
}

@Composable
private fun TopImageWithBgAnimation(modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
    ) {
        PulseAnimation(modifier = Modifier.size(dimensionResource(R.dimen.image_size_large_xx)))
        TopImage(modifier = Modifier.size(dimensionResource(R.dimen.image_size_large)))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopImage(modifier: Modifier = Modifier) {
    TooltipBox(
        modifier = modifier,
        positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
        tooltip = {
            PlainTooltip(caretProperties = CaretProperties(16.dp, 16.dp)) {
                Text(stringResource(R.string.top_image_tooltip))
            }
        },
        state = rememberTooltipState(isPersistent = true)
    ) {
        Image(
            modifier = modifier.padding(dimensionResource(R.dimen.padding_small)),
            painter = painterResource(R.drawable.cupcake),
            contentDescription = null
        )
    }
}

@Composable
private fun PulseAnimation(modifier: Modifier = Modifier) {
    if (LocalInspectionMode.current) return

    DotLottieAnimation(
        source = DotLottieSource.Asset("dashboard_animation.json"),
        autoplay = true,
        loop = true,
        speed = 1f,
        useFrameInterpolation = false,
        playMode = Mode.FORWARD,
        modifier = modifier.fillMaxSize()
    )
}

@Preview
@Composable
fun HomeScreenPreview() {
    MyComposeTheme {
        HomeScreen(
            modifier = Modifier.fillMaxSize(),
            onClick = {}
        )
    }
}
