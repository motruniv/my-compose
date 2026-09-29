package com.example.mycompose.android_snippets.navigation3

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mycompose.android_snippets.ui.theme.PastelBlue
import com.example.mycompose.android_snippets.ui.theme.PastelGreen
import com.example.mycompose.android_snippets.ui.theme.PastelMauve
import com.example.mycompose.android_snippets.ui.theme.PastelOrange
import com.example.mycompose.android_snippets.ui.theme.PastelPink
import com.example.mycompose.android_snippets.ui.theme.PastelPurple
import com.example.mycompose.android_snippets.ui.theme.PastelRed
import com.example.mycompose.android_snippets.ui.theme.PastelYellow

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun ContentBase(
    title: String,
    modifier: Modifier = Modifier.Companion,
    onNext: (() -> Unit)? = null,
    content: (@Composable () -> Unit)? = null,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(48.dp))
    ) {
        Title(title)
        if (content != null) content()
        if (onNext != null) {
            Button(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                onClick = onNext
            ) {
                Text("Next")
            }
        }
    }
}

@Composable
fun ColumnScope.Title(title: String) {
    Text(
        modifier = Modifier
            .padding(24.dp)
            .align(Alignment.CenterHorizontally),
        fontWeight = FontWeight.Bold,
        text = title
    )
}

@Composable
fun ContentRed(
    title: String,
    modifier: Modifier = Modifier.Companion,
    onNext: (() -> Unit)? = null,
    content: (@Composable () -> Unit)? = null,
) = ContentBase(
    title = title,
    modifier = modifier.background(PastelRed),
    onNext = onNext,
    content = content
)

@Composable
fun ContentOrange(
    title: String,
    modifier: Modifier = Modifier.Companion,
    onNext: (() -> Unit)? = null,
    content: (@Composable () -> Unit)? = null,
) = ContentBase(
    title = title,
    modifier = modifier.background(PastelOrange),
    onNext = onNext,
    content = content
)

@Composable
fun ContentYellow(
    title: String,
    modifier: Modifier = Modifier.Companion,
    onNext: (() -> Unit)? = null,
    content: (@Composable () -> Unit)? = null,
) = ContentBase(
    title = title,
    modifier = modifier.background(PastelYellow),
    onNext = onNext,
    content = content
)

@Composable
fun ContentGreen(
    title: String,
    modifier: Modifier = Modifier.Companion,
    onNext: (() -> Unit)? = null,
    content: (@Composable () -> Unit)? = null,
) = ContentBase(
    title = title,
    modifier = modifier.background(PastelGreen),
    onNext = onNext,
    content = content
)

@Composable
fun ContentBlue(
    title: String,
    modifier: Modifier = Modifier.Companion,
    onNext: (() -> Unit)? = null,
    content: (@Composable () -> Unit)? = null,
) = ContentBase(
    title = title,
    modifier = modifier.background(PastelBlue),
    onNext = onNext,
    content = content
)

@Composable
fun ContentMauve(
    title: String,
    modifier: Modifier = Modifier.Companion,
    onNext: (() -> Unit)? = null,
    content: (@Composable () -> Unit)? = null,
) = ContentBase(
    title = title,
    modifier = modifier.background(PastelMauve),
    onNext = onNext,
    content = content
)

@Composable
fun ContentPurple(
    title: String,
    modifier: Modifier = Modifier.Companion,
    onNext: (() -> Unit)? = null,
    content: (@Composable () -> Unit)? = null,
) = ContentBase(
    title = title,
    modifier = modifier.background(PastelPurple),
    onNext = onNext,
    content = content
)

@Composable
fun ContentPink(
    title: String,
    modifier: Modifier = Modifier.Companion,
    onNext: (() -> Unit)? = null,
    content: (@Composable () -> Unit)? = null,
) = ContentBase(
    title = title,
    modifier = modifier.background(PastelPink),
    onNext = onNext,
    content = content
)