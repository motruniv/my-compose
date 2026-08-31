package com.example.mycompose.intro_coroutines.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mycompose.R
import com.example.mycompose.common.core.log
import com.example.mycompose.common.core.logt
import com.example.mycompose.common.ui.menus.SimpleSpinnerUiEvents
import com.example.mycompose.common.ui.menus.SimpleSpinnerUiState
import com.example.mycompose.common.ui.utils.UiText
import com.example.mycompose.intro_coroutines.contributors.Contributors
import com.example.mycompose.intro_coroutines.contributors.Params
import com.example.mycompose.intro_coroutines.contributors.User
import com.example.mycompose.intro_coroutines.contributors.Variant
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.job
import kotlinx.coroutines.launch

data class GitHubContributorsState(
    val password: String = "",
    val org: String = "",
    val variant: Variant = Variant.BLOCKING,
    val usedVariant: Variant? = null,
    val contributors: List<User> = listOf(),
    val newLoadingEnabled: Boolean = true,
    val cancellationEnabled: Boolean = false,
    val showLoadingProgress: Boolean = false,
    val loadingStatus: String = ""
) {
    val passwordHasErrors: Boolean
        get() = password.isEmpty()

    val orgHasErrors: Boolean
        get() = org.isBlank()

    val correctInput: Boolean
        get() = !passwordHasErrors && !orgHasErrors
}

private fun getParamsFromState(state: GitHubContributorsState): Params = Params(
    password = state.password,
    org = state.org.trim(),
    variant = state.variant
)

sealed interface GitHubContributorsUiEvent {
    data class ShowToast(val message: String) : GitHubContributorsUiEvent
    data object CloseDataInput : GitHubContributorsUiEvent
}

open class GitHubContributorsViewModel(application: Application) : AndroidViewModel(application), Contributors {

    override val job: Job = Job(viewModelScope.coroutineContext.job)
    override var loadingJob: Job? = null

    private val _uiState = MutableStateFlow(GitHubContributorsState())
    val uiState: StateFlow<GitHubContributorsState> = _uiState.asStateFlow()

    private val _uiEvent = MutableSharedFlow<GitHubContributorsUiEvent>(
        replay = 0,
        extraBufferCapacity = 1
    )
    val uiEvent: SharedFlow<GitHubContributorsUiEvent> = _uiEvent.asSharedFlow()

    init {
        init()
    }

    final override fun init() {
        super.init()
    }

    fun updatePassword(value: String) {
        _uiState.update { currentState -> currentState.copy(password = value) }
    }

    fun updateOrganization(value: String) {
        _uiState.update { currentState -> currentState.copy(org = value) }
    }

    //region Selected variant

    fun getAllVariants(): List<Variant> {
        return Variant.entries
    }

    override fun getSelectedVariant(): Variant {
        return getParams().variant
    }

    fun updateSelectedVariant(selectedVariant: String) {
        logt("selectedVariant = $selectedVariant")

        _uiState.update { currentState ->
            currentState.copy(
                variant = Variant.valueOf(selectedVariant)
            )
        }
    }

    fun getVariantSpinnerUiState() = SimpleSpinnerUiState(
        getAllVariants().map { it.toString() },
        getSelectedVariant().toString(),
        UiText.StringResource(R.string.variant)
    )

    fun getVariantSpinnerUiEvents() = SimpleSpinnerUiEvents(
        ::updateSelectedVariant
    )

    //endregion

    override fun updateUsedVariant(usedVariant: Variant) {
        logt("Used loading variant: $usedVariant")
        _uiState.update { currentState -> currentState.copy(usedVariant = usedVariant) }
    }

    override fun updateContributors(users: List<User>) {
        logt("contributors = $users")
        _uiState.update { currentState -> currentState.copy(contributors = users) }
    }

    override fun setLoadingStatus(text: String, iconRunning: Boolean) {
        log(text)

        _uiState.update { currentState ->
            currentState.copy(
                loadingStatus = text,
                showLoadingProgress = iconRunning
            )
        }
    }

    override fun setActionsStatus(newLoadingEnabled: Boolean, cancellationEnabled: Boolean) {
        _uiState.update { currentState ->
            currentState.copy(
                newLoadingEnabled = newLoadingEnabled,
                cancellationEnabled = cancellationEnabled
            )
        }
    }

    override fun addOnWindowClosingListener(listener: () -> Unit) {
//        TODO("Not yet implemented")
    }

    override fun onFinishLoading(error: Throwable?) {
        viewModelScope.launch {
            if (error != null) {
                _uiEvent.emit(GitHubContributorsUiEvent.ShowToast("Loading completed with error"))
            } else {
                _uiEvent.emit(GitHubContributorsUiEvent.ShowToast("Loading completed successfully"))
                _uiEvent.emit(GitHubContributorsUiEvent.CloseDataInput)
            }
        }
    }

    override fun setParams(params: Params) {
        _uiState.update { currentState ->
            currentState.copy(
                password = params.password,
                org = params.org,
                variant = params.variant
            )
        }
    }

    override fun getParams(): Params {
        return getParamsFromState(uiState.value)
    }

    override fun getAppContext(): Context {
        return getApplication<Application>().applicationContext
    }
}
