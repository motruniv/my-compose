package com.example.mycompose._drafts.preview

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.ConstraintSet
import androidx.constraintlayout.compose.layoutId
import com.example.mycompose.ui.theme.MyComposeTheme

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun DecoupledConstraintLayout(portraitOrientation: Boolean = true) {
    BoxWithConstraints {
//        val portraitOrientation = (minWidth < 600.dp) // 'minWidth' is from the BoxWithConstraintsScope

        val constraints = if (portraitOrientation) {
            portraitDecoupledConstraints(margin = 16.dp) // Portrait constraints
        } else {
            landscapeDecoupledConstraints(margin = 16.dp) // Landscape constraints
        }

        ConstraintLayout(constraints) {
            Button(
                onClick = { /* Do something */ },
                modifier = Modifier.layoutId("button")
            ) {
                Text("Button")
            }

            Text("Text", Modifier.layoutId("text"))
        }
    }
}

private fun portraitDecoupledConstraints(margin: Dp): ConstraintSet {
    return ConstraintSet {
        val button = createRefFor("button")
        val text = createRefFor("text")

        constrain(button) {
            top.linkTo(parent.top, margin = margin)
        }
        constrain(text) {
            top.linkTo(button.bottom, margin)
            bottom.linkTo(parent.bottom, margin)
            start.linkTo(parent.start)
            end.linkTo(parent.end)
        }
    }
}

private fun landscapeDecoupledConstraints(margin: Dp): ConstraintSet {
    return ConstraintSet {
        val button = createRefFor("button")
        val text = createRefFor("text")

        constrain(button) {
            start.linkTo(parent.start, margin = margin)
        }
        constrain(text) {
            start.linkTo(button.end, margin)
            end.linkTo(parent.end, margin)
            top.linkTo(parent.top)
            bottom.linkTo(parent.bottom)
        }
    }
}

@Preview
@Composable
fun PortraitDecoupledConstraintLayoutPreview() {
    MyComposeTheme {
        Surface {
            DecoupledConstraintLayout(true)
        }
    }
}

@Preview
@Composable
fun LandscapeDecoupledConstraintLayoutPreview() {
    MyComposeTheme {
        Surface {
            DecoupledConstraintLayout(false)
        }
    }
}