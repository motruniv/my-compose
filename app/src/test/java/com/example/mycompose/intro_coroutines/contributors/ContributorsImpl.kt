package com.example.mycompose.intro_coroutines.contributors

import android.content.Context
import com.example.mycompose.test_utils.core.prn
import kotlinx.coroutines.Job

/**
 * Implementation of the Contributors interface for unit testing.
 */
class ContributorsImpl(
    override val job: Job = Job(),
    var variant: Variant = Variant.BLOCKING,
    val onComplete: () -> Unit = {}
) : Contributors {

    override var loadingJob: Job? = null

    override fun getSelectedVariant(): Variant {
        return getParams().variant
    }

    override fun updateUsedVariant(usedVariant: Variant) {
    }

    override fun updateContributors(users: List<User>) {
        prn("Contributors count: ${users.size}")
    }

    override fun setLoadingStatus(text: String, iconRunning: Boolean) {
    }

    override fun setActionsStatus(newLoadingEnabled: Boolean, cancellationEnabled: Boolean) {
        if (newLoadingEnabled) {
            onComplete()
        }
    }

    override fun addOnWindowClosingListener(listener: () -> Unit) {
    }

    override fun setParams(params: Params) {
    }

    override fun getParams(): Params {
        checkParams()
        return Params(USERNAME, PASSWORD, ORG, variant)
    }

    override fun getAppContext(): Context {
        throw UnsupportedOperationException("The getAppContext() function should not be used in unit tests")
    }

    fun checkParams() {
        if (USERNAME.isBlank() || PASSWORD.isBlank() && ORG.isBlank()) {
            throw IllegalArgumentException("Username, password, and organization cannot be empty")
        }
    }

    companion object {
        const val USERNAME: String = ""
        const val PASSWORD: String = ""
        const val ORG: String = "bumptech" // "kotlin"
    }
}