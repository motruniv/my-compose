package com.example.mycompose.component_research.ui.home_screen.edit_page

import android.util.Log
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicSecureTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.LocalAutofillHighlightColor
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.delete
import androidx.compose.foundation.text.input.insert
import androidx.compose.foundation.text.input.maxLength
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.then
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecureTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalAutofillManager
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.substring
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.text.isDigitsOnly
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mycompose.LOG_TAG
import com.example.mycompose.component_research.data.DataSource
import com.example.mycompose.component_research.ui.home_screen.ColumnSpacer
import com.example.mycompose.component_research.ui.home_screen.OutlinedCardWithPadding
import com.example.mycompose.component_research.ui.home_screen.RowSpacer
import com.example.mycompose.component_research.ui.theme.ComponentResearchTheme

@Composable
fun TextFieldShowcase() {
    Column {
        RainbowColorsTextField()
        ColumnSpacer()
        PhoneNumberTextField()
        ColumnSpacer()
        PhoneNumberTextField2()
        ColumnSpacer()
        ValidatingInputTextField()
        ColumnSpacer()
        ValidatingInputTextField2()
        ColumnSpacer()

        OutlinedCardWithPadding(containerColor = Color.Transparent) {
            UsernameTextField()
            ColumnSpacer()
            PasswordTextField()
        }

        ColumnSpacer()
        PasswordTextField2()
        ColumnSpacer()
        NewTextFieldAddMarkdownEmphasis()
        ColumnSpacer()
        NewNoLeadingZeros()

        ColumnSpacer()
        Text(
            text = "The end",
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun RainbowColorsTextField() {
    val repeatingText = "long text"
    val initialText = StringBuilder(repeatingText.capitalize()).apply {
        repeat(15) {
            append(", $repeatingText")
        }
    }.toString()

    val brush = remember { Brush.linearGradient(colors = DataSource.rainbowColors) }

    TextField(
        state = rememberTextFieldState(initialText),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        textStyle = TextStyle(brush = brush)
    )
}

@Composable
fun PhoneNumberTextField() {
    val phoneNumberState = rememberTextFieldState()

    LaunchedEffect(phoneNumberState) {
        phoneNumberState.edit { // TextFieldBuffer scope
            append("1234567890")
        }
    }

    TextField(
        state = phoneNumberState,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        inputTransformation = InputTransformation.maxLength(10).then(
            InputTransformation { // TextFieldBuffer scope
                if (!asCharSequence().isDigitsOnly()) {
                    revertAllChanges()
                }
            }),
        outputTransformation = OutputTransformation {
            if (length > 0) insert(0, "(")
            if (length > 4) insert(4, ")")
            if (length > 8) insert(8, "-")
        }
    )
}

@Composable
fun PhoneNumberTextField2() {
    val phoneNumberState = rememberTextFieldState("1234567890")

    OutlinedTextField(
        state = phoneNumberState,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        inputTransformation = InputTransformation.maxLength(10).then {
            if (!asCharSequence().isDigitsOnly()) {
                revertAllChanges()
            }
        },
        outputTransformation = {
            if (length > 0) insert(0, "(")
            if (length >= 4) insert(4, ")")
            if (length >= 8) insert(8, "-")
        }
    )
}

@Composable
private fun ValidatingInputTextField() {
    val emailViewModel: EmailViewModel = viewModel<EmailViewModel>(key = "EmailViewModel_1")

    ValidatingInputTextField(
        email = emailViewModel.email,
        updateState = { input -> emailViewModel.updateEmail(input) },
        validatorHasErrors = emailViewModel.emailHasErrors
    )
}

@Composable
fun ValidatingInputTextField(
    email: String,
    updateState: (String) -> Unit,
    validatorHasErrors: Boolean
) {
    OutlinedTextField(
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        value = email,
        onValueChange = updateState,
        label = { Text("Email") },
        isError = validatorHasErrors,
        supportingText = {
            if (validatorHasErrors) {
                Text("Incorrect email format.")
            }
        }
    )
}

@Composable
private fun ValidatingInputTextField2() {
    val emailViewModel: EmailViewModel = viewModel<EmailViewModel>(key = "EmailViewModel_2")

    ValidatingInputTextField2(
        email = emailViewModel.email,
        updateState = { input -> emailViewModel.updateEmail(input) },
        validatorHasErrors = emailViewModel.emailHasErrors,
        autofillHighlightColor = Color(0x4dff0000)
    )
}

@Composable
fun ValidatingInputTextField2(
    email: String,
    updateState: (String) -> Unit,
    validatorHasErrors: Boolean,
    autofillHighlightColor: Color = Color(0x4dffeb3b)
) {

    CompositionLocalProvider(LocalAutofillHighlightColor provides autofillHighlightColor) {
        OutlinedTextField(
            state = rememberTextFieldState(email),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            inputTransformation = { updateState(asCharSequence().toString()) },
            label = { Text("Email") },
            isError = validatorHasErrors,
            supportingText = {
                if (validatorHasErrors) {
                    Text("Incorrect email format.")
                }
            },
            modifier = Modifier.semantics { contentType = ContentType.EmailAddress }
        )
    }
}

@Composable
private fun UsernameTextField() {
    val autofillManager = LocalAutofillManager.current
    Log.i(LOG_TAG, "autofillManager = $autofillManager")

    Row {
        TextField(
            state = rememberTextFieldState(),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            label = { Text("Username") },
            modifier = Modifier.semantics { contentType = ContentType.Username },
        )

        RowSpacer()
        Button(onClick = { autofillManager?.commit() }) { Text("Save") }
    }
}

@Composable
private fun PasswordTextField() {
    var showPassword by remember { mutableStateOf(false) }

    SecureTextField(
        state = rememberTextFieldState(),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        textObfuscationMode = if (showPassword) TextObfuscationMode.Visible else TextObfuscationMode.RevealLastTyped,
        trailingIcon = {
            Icon(
                imageVector = if (showPassword) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                contentDescription = "Toggle password visibility",
                modifier = Modifier.clickable { showPassword = !showPassword }
            )
        },
        modifier = Modifier.semantics { contentType = ContentType.Password },
    )
}

@Composable
fun PasswordTextField2() {
    val state = remember { TextFieldState() }
    var showPassword by remember { mutableStateOf(false) }

    BasicSecureTextField(
        state = state,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        textObfuscationMode = if (showPassword) TextObfuscationMode.Visible else TextObfuscationMode.RevealLastTyped,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.LightGray, RoundedCornerShape(6.dp))
            .padding(6.dp)
            .semantics { contentType = ContentType.PhoneNumber }, // Set the wrong ContentType to avoid autofilling with the password.
        decorator = { innerTextField ->
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 16.dp, end = 48.dp)
                ) {
                    innerTextField()
                }
                Icon(
                    imageVector = if (showPassword) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                    contentDescription = "Toggle password visibility",
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .requiredSize(48.dp)
                        .padding(16.dp)
                        .clickable { showPassword = !showPassword }
                )
            }
        }
    )
}

@Composable
fun OldNoLeadingZeroes() {
    var input by rememberSaveable { mutableStateOf("") }

    TextField(
        value = input,
        onValueChange = { newText ->
            input = newText.trimStart { it == '0' }
        }
    )
}

@Composable
fun NewNoLeadingZeros() {
    TextField(
        state = rememberTextFieldState("000123"),
        inputTransformation = InputTransformation {
            while (length > 0 && charAt(0) == '0') delete(0, 1)
        }
    )
}

@Composable
fun OldTextFieldAddMarkdownEmphasis() {
    var markdownState by remember { mutableStateOf(TextFieldValue()) }

    Row {
        TextField(
            value = markdownState,
            onValueChange = { markdownState = it },
            maxLines = 10
        )

        RowSpacer()

        Button(onClick = {
            // add ** decorations around the current selection, also preserve the selection
            markdownState = with(markdownState) {
                copy(
                    text = buildString {
                        append(text.take(selection.min))
                        append("**")
                        append(text.substring(selection))
                        append("**")
                        append(text.drop(selection.max))
                    },
                    selection = TextRange(selection.min + 2, selection.max + 2)
                )
            }
        }) {
            Text("Bold")
        }
    }
}

@Composable
fun NewTextFieldAddMarkdownEmphasis() {
    val markdownState = rememberTextFieldState("")

    Row {
        TextField(
            state = markdownState,
            lineLimits = TextFieldLineLimits.MultiLine(1, 10)
        )

        RowSpacer()

        Button(onClick = {
            // add ** decorations around the current selection
            markdownState.edit {
                insert(originalSelection.max, "**")
                insert(originalSelection.min, "**")
                selection = TextRange(originalSelection.min + 2, originalSelection.max + 2)
            }
        }) {
            Text("Bold")
        }
    }
}

@Preview(showBackground = true, apiLevel = 34)
@Composable
fun TextFieldShowcasePreview() {
    ComponentResearchTheme {
        TextFieldShowcase()
    }
}
