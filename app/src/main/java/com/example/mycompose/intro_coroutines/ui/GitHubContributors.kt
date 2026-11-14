package com.example.mycompose.intro_coroutines.ui

import android.annotation.SuppressLint
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mycompose.R
import com.example.mycompose.common.core.log
import com.example.mycompose.common.ui.menus.SimpleSpinner
import com.example.mycompose.common.ui.utils.ThemedPreviews
import com.example.mycompose.component_research.ui.home_screen.ColumnSpacer
import com.example.mycompose.component_research.ui.home_screen.RowSpacer
import com.example.mycompose.intro_coroutines.contributors.User
import com.example.mycompose.intro_coroutines.contributors.Variant
import com.example.mycompose.ui.ViewModelFactoryForPreview
import com.example.mycompose.ui.app_theme.MyComposeTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GitHubContributors(
    modifier: Modifier = Modifier,
    viewModel: GitHubContributorsViewModel = viewModel(
        factory = if (LocalInspectionMode.current) ViewModelFactoryForPreview()
        else IntroCoroutinesViewModelProvider.Factory
    )
) {
    // Maybe this is redundant if NavController is used and the current screen is removed from
    // the stack when navigating to a new screen.
    DisposableEffect(Unit) {
        onDispose {
            viewModel.onCancelLoading()
        }
    }

    val contributorsUiState by viewModel.uiState.collectAsStateWithLifecycle()

    val bottomSheetScaffoldState = rememberBottomSheetScaffoldState(
        bottomSheetState = rememberStandardBottomSheetState(initialValue = SheetValue.Expanded)
    )

    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is GitHubContributorsUiEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }

                GitHubContributorsUiEvent.CloseDataInput -> {
                    bottomSheetScaffoldState.bottomSheetState.partialExpand()
                }
            }
        }
    }

    BottomSheetScaffold(
        modifier = modifier.fillMaxSize(),
        scaffoldState = bottomSheetScaffoldState,
        sheetPeekHeight = 40.dp,
        sheetContent = {
            DataInput(viewModel = viewModel)
            ColumnSpacer()
        }
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    top = contentPadding.calculateTopPadding(),
                    bottom = contentPadding.calculateBottomPadding()
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Title()
            ColumnSpacer(4.dp)

            LoadingStatus(
                contributorsUiState.showLoadingProgress,
                contributorsUiState.loadingStatus
            )

            LoadingResults(
                contributorsUiState.usedVariant,
                contributorsUiState.contributors,
                Modifier.width(dimensionResource(R.dimen.min_text_field_width))
            )
        }
    }
}

@Composable
private fun DataInput(viewModel: GitHubContributorsViewModel, onStartLoading: () -> Unit = {}) {
    val contributorsUiState by viewModel.uiState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    val inputFieldModifier = Modifier.width(dimensionResource(R.dimen.min_text_field_width))

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedTextField(
            modifier = inputFieldModifier,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
            visualTransformation = PasswordVisualTransformation(),
            value = contributorsUiState.password,
            onValueChange = { viewModel.updatePassword(it) },
            label = { Text(stringResource(R.string.personal_access_token)) },
            isError = contributorsUiState.passwordHasErrors,
            supportingText = if (contributorsUiState.passwordHasErrors) {
                { Text(stringResource(R.string.token_cannot_be_empty)) }
            } else null
        )

        OutlinedTextField(
            modifier = inputFieldModifier,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            value = contributorsUiState.org,
            onValueChange = { viewModel.updateOrganization(it) },
            label = { Text(stringResource(R.string.organization)) },
            isError = contributorsUiState.orgHasErrors,
            supportingText = if (contributorsUiState.orgHasErrors) {
                { Text(stringResource(R.string.organization_cannot_be_blank)) }
            } else null
        )

        SimpleSpinner(
            inputFieldModifier,
            viewModel.getVariantSpinnerUiState(),
            viewModel.getVariantSpinnerUiEvents()
        )

        ColumnSpacer()

        Row {
            Button(
                enabled = with(contributorsUiState) { newLoadingEnabled && correctInput },
                onClick = {
                    onStartLoading()
                    focusManager.clearFocus()
                    viewModel.onLoadContributorsRequest()
                }
            ) {
                Text(stringResource(R.string.load_contributors))
            }

            RowSpacer()

            OutlinedButton(
                enabled = contributorsUiState.cancellationEnabled,
                onClick = { viewModel.onCancelLoading() }
            ) {
                Text(stringResource(R.string.cancel))
            }
        }
    }
}

@Composable
fun Title() {
    Text(
        text = stringResource(R.string.github_contributors),
        fontWeight = FontWeight.Bold
    )
}

@Composable
fun LoadingStatus(showLoadingProgress: Boolean, loadingStatus: String) {
    Row {
        if (showLoadingProgress) {
            CircularProgressIndicator(
                modifier = Modifier
                    .padding(vertical = dimensionResource(R.dimen.padding_small_x))
                    .size(dimensionResource(R.dimen.image_size_small_x))
            )
        }

        RowSpacer()
        Text(loadingStatus)
    }
}

@Composable
fun LoadingResults(usedVariant: Variant?, contributors: List<User>, modifier: Modifier = Modifier) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        usedVariant?.let {
            val loadedContributors =
                "Loaded ${contributors.size} contributors by $it"
            log(loadedContributors)

            ColumnSpacer(4.dp)
            HorizontalDivider()
            ColumnSpacer()

            Text(
                text = loadedContributors,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            ColumnSpacer()
            UserContributionsHeader(modifier)
        }

        LazyColumn(modifier = modifier) {
            items(contributors) {
                UserContributions(it)
            }
        }
    }
}

@Composable
fun UserContributionsHeader(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = stringResource(R.string.login),
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        RowSpacer()

        Text(
            text = stringResource(R.string.contributions),
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun UserContributions(
    user: User,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = user.login,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        RowSpacer()

        Text(
            text = user.contributions.toString(),
            maxLines = 1,
            overflow = TextOverflow.Visible,
        )
    }
}

@SuppressLint("ViewModelConstructorInComposable")
@ThemedPreviews
@Composable
fun GitHubContributorsPreview() {
    MyComposeTheme {
        GitHubContributors()
    }
}

@ThemedPreviews
@Composable
fun LoadingResultsPreview() {
    val contributors = listOf(
        User("User name", 3),
        User("User long name long name long name", 35)
    )

    MyComposeTheme {
        Surface {
            LoadingResults(Variant.PROGRESS_CHANNELS, contributors, Modifier.width(280.dp))
        }
    }
}