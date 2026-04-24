package com.example.mycompose.intro_coroutines.contributors

import android.content.Context
import com.example.mycompose.test_utils.core.prn
import kotlinx.coroutines.Job

/**
 * Implementation of the Contributors interface for unit testing.
 */
class ContributorsImpl(
    override var job: Job = Job(),
    var variant: Variant = Variant.BLOCKING,
    private val successfulLoading: Boolean = true,
    val onComplete: ContributorsImpl.() -> Unit = {}
) : Contributors {

    override var loadingJob: Job? = null

    var contributorsCount: Int = 0
        private set

    override fun getSelectedVariant(): Variant {
        return getParams().variant
    }

    override fun updateUsedVariant(usedVariant: Variant) {
    }

    override fun updateContributors(users: List<User>) {
        prn("Contributors count: ${users.size}")
        contributorsCount = users.size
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
        val password = if (successfulLoading) PASSWORD else ""
        return Params(password, ORG, variant)
    }

    override fun getAppContext(): Context {
        throw UnsupportedOperationException("The getAppContext() function should not be used in unit tests")
    }

    fun checkParams() {
        if (PASSWORD.isBlank() || ORG.isBlank()) {
            throw IllegalArgumentException("Password and organization cannot be empty")
        }
    }

    companion object {
        const val PASSWORD: String = ""
        const val ORG: String = "bumptech" // "kotlin"
        const val CONTRIBUTORS_COUNT: Int = 317 // NOTEOF: This value may change
    }
}