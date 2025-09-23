package com.example.mycompose.component_research.ui.home_screen.image_page

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import coil.decode.SvgDecoder
import coil.request.ImageRequest
import coil.size.Size
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.example.mycompose.LOG_TAG
import com.example.mycompose.R
import com.example.mycompose.common.network.DelayingInterceptor
import com.example.mycompose.component_research.ui.common.DisplayComposableWithDelay
import com.example.mycompose.component_research.ui.home_screen.ColumnSpacer
import com.example.mycompose.component_research.ui.home_screen.OutlinedCardWithPadding
import com.example.mycompose.component_research.ui.theme.ComponentResearchTheme

@Composable
fun ImageShowcase() {
    Column {
        LoadImageFromDisk()
        ColumnSpacer()
        DisplayComposableWithDelay { LoadImageUsingGlide() }
        ColumnSpacer()
        LoadImageUsingCoil()
        ColumnSpacer()

        OutlinedCardWithPadding(containerColor = Color.Transparent) {
            Text(
                text = "SVG images",
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            LoadSvgImageUsingCoil()
            ColumnSpacer()
            LoadSvgImageUsingCoil_CustomImageRequest()
            ColumnSpacer()
            LoadSvgImageUsingCoil_CustomImageLoader()
            ColumnSpacer()
            LoadSvgImageUsingCoil_AsyncImagePainter()
        }
    }
}

@Composable
fun LoadImageFromDisk() {
    Image(
        painter = painterResource(id = R.drawable.ic_launcher_foreground),
        contentDescription = null,
        modifier = Modifier.fillMaxWidth().background(Color.LightGray)
    )
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun LoadImageUsingGlide() {
    GlideImage(
        model = "https://raw.githubusercontent.com/bumptech/glide/refs/heads/master/static/glide_logo.png",
        contentDescription = "Translated description of what the image contains",
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun LoadImageUsingCoil() {
    AsyncImage(
        model = "https://www.instacart.com/company/wp-content/uploads/2020/12/coil-logo-1050x525.jpg",
        contentDescription = "Translated description of what the image contains"
    )
}

//region SVG images

/**
 * Uses the ImageLoader singleton configured in the MyComposeApplication class.
 * This is the recommended approach.
 */
@Composable
fun LoadSvgImageUsingCoil() {
    val imageUrls = listOf(
        "https://www.svgrepo.com/show/74274/clock.svg",
        "https://www.svgrepo.com/show/514079/clock.svg",
        "https://www.svgrepo.com/show/479591/clock-5.svg",
        "https://www.svgrepo.com/show/530652/clock.svg",
        "https://www.svgrepo.com/show/513287/clock.svg",
        "https://www.svgrepo.com/show/421830/clock-event-planner.svg",
        "https://www.svgrepo.com/show/336315/BAD-URL.svg",
        "https://www.svgrepo.com/show/336315/clock-tower.svg",
    )

    FlowRow(modifier = Modifier.fillMaxWidth()) {
        imageUrls.forEach { imageUrl ->
            AsyncImage(
                model = imageUrl,
                contentDescription = "Translated description of what the image contains",
                placeholder = painterResource(R.drawable.loading_img),
                error = painterResource(R.drawable.ic_broken_image),
                contentScale = ContentScale.FillWidth,
                modifier = Modifier
                    .fillMaxWidth(fraction = 1f / 3)
                    .padding(8.dp)
//                    .background(Color.LightGray)
            )
        }
    }
}

@Composable
fun LoadSvgImageUsingCoil_CustomImageRequest() {
//    val imageUrl = "https://raw.githubusercontent.com/coil-kt/coil/main/logo.svg" // Looks like this is a malformed SVG
    val imageUrl = "https://www.svgrepo.com/show/530652/clock.svg"

    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(imageUrl)
            .decoderFactory(SvgDecoder.Factory())
            .build(),
        contentDescription = "Translated description of what the image contains",
        placeholder = painterResource(R.drawable.loading_img),
        error = painterResource(R.drawable.ic_broken_image),
        contentScale = ContentScale.FillWidth,
        modifier = Modifier.fillMaxWidth()
    )
}

@SuppressLint("SuspiciousIndentation")
@Suppress("DEPRECATION")
@Composable
fun LoadSvgImageUsingCoil_CustomImageLoader() {
    val loadingDelay: Long = 5000
    val customImageLoader = ImageLoader.Builder(LocalContext.current)
        .components {
            add(SvgDecoder.Factory())
            add(DelayingInterceptor(loadingDelay)) // Recommended approach to delay image loading
//            add(DelayingFetcher.Factory(loadingDelay))
        }
        .build()

    val imageUrl = "https://www.svgrepo.com/show/513287/clock.svg"

//    CompositionLocalProvider(LocalImageLoader provides customImageLoader) {
        AsyncImage(
            model = imageUrl,
            contentDescription = null,
            imageLoader = customImageLoader,
            placeholder = painterResource(R.drawable.loading_img),
            error = painterResource(R.drawable.ic_broken_image),
            contentScale = ContentScale.FillWidth,
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 64.dp, vertical = 8.dp)
        )
//    }
}

@Composable
fun LoadSvgImageUsingCoil_AsyncImagePainter() {
    val imageUrl = "https://www.svgrepo.com/show/421830/clock-event-planner.svg"
    val painter = rememberAsyncImagePainter(
        ImageRequest.Builder(LocalContext.current).data(imageUrl).size(Size.ORIGINAL).build()
    )
    Log.v(LOG_TAG,"painter.state = ${painter.state}")

    when (painter.state) {
        is AsyncImagePainter.State.Loading -> {
            CircularProgressIndicator(
                modifier = Modifier.size(50.dp)
            )
        }
        is AsyncImagePainter.State.Success -> {
            Image(
                painter = painter,
                contentDescription = null,
                contentScale = ContentScale.FillWidth,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 64.dp, vertical = 8.dp)
            )
        }
        is AsyncImagePainter.State.Error -> {
            Text(text = "Error loading image.")
        }
        else -> {
            // Do nothing for other states
        }
    }
}

//endregion

@Preview(showBackground = true, apiLevel = 34)
@Composable
fun ImageShowcasePreview() {
    ComponentResearchTheme {
        ImageShowcase()
    }
}
