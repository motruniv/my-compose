package com.example.mycompose.common.ui.dialogs

import android.content.res.Configuration
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.example.mycompose.R
import com.example.mycompose.common.ui.texts.HtmlText
import com.example.mycompose.ui.app_theme.MyComposeTheme

@Composable
fun InfoDialog(
    infoHtml: String,
    modifier: Modifier = Modifier,
    textAlign: TextAlign? = null,
    buttonText: String = stringResource(R.string.got_it),
    onDismissRequest: () -> Unit
) {
    AlertDialog(
        icon = { Icon(Icons.Default.Info, contentDescription = null) },
        text = { HtmlText(infoHtml, textAlign = textAlign) },
        modifier = modifier,
        onDismissRequest = { onDismissRequest() },
        confirmButton = {
            TextButton(
                onClick = { onDismissRequest() }
            ) {
                Text(buttonText)
            }
        }
    )
}

@Preview(name = " Light Mode", apiLevel = 34, showBackground = true, widthDp = 360, heightDp = 640)
@Preview(name = "Dark Mode", apiLevel = 34, uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true, widthDp = 360, heightDp = 640)
@Composable
fun InfoDialogPreview() {
    MyComposeTheme {
        val path = "https://github.com/motruniv/my-compose"
        val infoHtml = "This project is hosted on GitHub at the following path:<br /> <a href=\"$path\">$path</a>"

        InfoDialog(infoHtml, buttonText = "Ok", onDismissRequest = {})
    }
}