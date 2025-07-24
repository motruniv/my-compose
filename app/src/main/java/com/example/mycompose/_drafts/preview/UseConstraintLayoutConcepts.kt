package com.example.mycompose._drafts.preview

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ChainStyle
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.ConstraintSet
import androidx.constraintlayout.compose.layoutId
import com.example.mycompose.ui.theme.MyComposeTheme

@Composable
fun BarrierConcept() {
    ConstraintLayout(
        modifier = Modifier.fillMaxWidth()
    ) {
        val (text1, text2, button) = createRefs()
        val endBarrier = createEndBarrier(text1, text2)

        Text(
            text = "Text 1",
            modifier = Modifier.constrainAs(text1) {
                top.linkTo(parent.top, margin = 16.dp)
                start.linkTo(parent.start, margin = 16.dp)
            }
        )

        Text(
            text = "Text 2 with a longer content",
            modifier = Modifier.constrainAs(text2) {
                top.linkTo(text1.bottom, margin = 8.dp)
                start.linkTo(parent.start, margin = 16.dp)
            }
        )

        Button(
            onClick = { /* TODO */ },
            modifier = Modifier.constrainAs(button) {
                start.linkTo(endBarrier, margin = 16.dp)
                top.linkTo(parent.top, margin = 16.dp)
            }
        ) {
            Text("Button")
        }
    }
}

@Composable
fun ChainConcept() {
    val constraints = chainConstraints()

    ConstraintLayout(
        constraints,
        Modifier.fillMaxWidth()
    ) {
        OutlinedButton(
            onClick = { /* Do something */ },
            modifier = Modifier.layoutId("button")
        ) {
            Text("Button")
        }

        Spacer(Modifier.layoutId("spacer").width(16.dp))

        Text(
            "Text",
            Modifier.layoutId("text")
        )
    }
}

@Composable
private fun chainConstraints() = ConstraintSet {
    val button = createRefFor("button")
    val spacer = createRefFor("spacer")
    val text = createRefFor("text")

//        val verticalChain = createVerticalChain(button, text, chainStyle = ChainStyle.Spread)
    val horizontalChain = createHorizontalChain(button, spacer, text, chainStyle = ChainStyle.Packed)

    constrain(text) {
        top.linkTo(button.top)
        bottom.linkTo(button.bottom)
    }
}

@Preview
@Composable
fun BarrierConceptPreview() {
    MyComposeTheme {
        Surface {
            BarrierConcept()
        }
    }
}

@Preview
@Composable
fun ChainConceptPreview() {
    MyComposeTheme {
        Surface {
            ChainConcept()
        }
    }
}
