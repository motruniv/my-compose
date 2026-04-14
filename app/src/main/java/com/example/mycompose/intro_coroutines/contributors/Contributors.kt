package com.example.mycompose.intro_coroutines.contributors

import android.annotation.SuppressLint
import android.content.Context
import android.os.StrictMode
import com.example.mycompose.common.core.log
import com.example.mycompose.intro_coroutines.contributors.Contributors.LoadingStatus.*
import com.example.mycompose.intro_coroutines.contributors.Variant.*
import kotlinx.coroutines.*
import com.example.mycompose.intro_coroutines.tasks.*
import kotlin.coroutines.CoroutineContext
import kotlin.system.exitProcess

enum class Variant {
    BLOCKING,         // Request1Blocking
    BACKGROUND,       // Request2Background
    CALLBACKS,        // Request3Callbacks
    SUSPEND,          // Request4Coroutine
    CONCURRENT,       // Request5Concurrent
    NOT_CANCELLABLE,  // Request6NotCancellable
    PROGRESS,         // Request6Progress
    PROGRESS_CONCURRENT, // Request6ProgressConcurrent
    PROGRESS_CHANNELS,   // Request6ProgressChannels
    CHANNELS;         // Request7Channels

    companion object {
        val DEFAULT = PROGRESS_CHANNELS
    }
}

interface Contributors: CoroutineScope {

    val job: Job
    var loadingJob: Job?

    override val coroutineContext: CoroutineContext
        get() = job + Dispatchers.Main

    fun init() {
        // FIXME: Handle the app termination
        // Save preferences and exit on closing the window
        addOnWindowClosingListener {
            job.cancel()
            saveParams()
            exitProcess(0)
        }

        // Load stored params (user & password values)
        loadInitialParams()
    }

    /** Start the loading if the 'Load ...' button was clicked */
    fun onLoadContributorsRequest() {
        log("onLoadContributorsRequest()")
        saveParams()
        loadContributors()
    }

    /** Cancel the loading job if the 'Cancel' button was clicked */
    fun onCancelLoading() {
        log("onCancelLoading()")
        loadingJob?.cancel()
        loadingJob = null
        updateLoadingStatus(CANCELED)
    }

    @SuppressLint("NewApi")
    fun loadContributors() {
        // NOTEOF: It is better to limit the use of objects like GitHubService to the repository.
        // That is, in this method, instead of 'service', it is better to use a 'repository' that
        // can be obtained from the ViewModel. The method itself can also be moved to the ViewModel.
        val (password, org, _) = getParams()
        val req = RequestData(password, org)

        clearResults()
        val service = createGitHubService(req.password)

        val startTime = System.currentTimeMillis()

        val usedVariant = getSelectedVariant()
        updateUsedVariant(usedVariant)

        when (usedVariant) {
            BLOCKING -> { // Blocking UI thread
                val currentPolicy = StrictMode.getThreadPolicy()
                val users: List<User>

                try {
                    StrictMode.setThreadPolicy(StrictMode.ThreadPolicy.Builder().permitAll().build()) // Temporarily permit everything
                    users = loadContributorsBlocking(service, req)
                } finally {
                    StrictMode.setThreadPolicy(currentPolicy)
                }

                updateResults(users, startTime)
            }
            BACKGROUND -> { // Blocking a background thread
                loadContributorsBackground(service, req) { users ->
                    updateResults(users, startTime)
                }
            }
            CALLBACKS -> { // Using callbacks
                loadContributorsCallbacks(service, req) { users ->
                    updateResults(users, startTime)
                }
            }
            SUSPEND -> { // Using coroutines
                launch {
                    val users = loadContributorsSuspend(service, req)
                    updateResults(users, startTime)
                }.setUpCancellation()
            }
            CONCURRENT -> { // Performing requests concurrently
                launch {
                    val users = loadContributorsConcurrent(service, req)
                    updateResults(users, startTime)
                }.setUpCancellation()
            }
            NOT_CANCELLABLE -> { // Performing requests in a non-cancellable way
                launch {
                    val users = loadContributorsNotCancellable(service, req)
                    updateResults(users, startTime)
                }.setUpCancellation()
            }
            PROGRESS -> { // Showing progress
                launch(Dispatchers.Default) {
                    loadContributorsProgress(service, req) { users, completed ->
                        updateResults(users, startTime, completed)
                    }
                }.setUpCancellation()
            }
            PROGRESS_CONCURRENT -> { // Showing progress with concurrency using shared state
                launch(Dispatchers.Default) {
                    loadContributorsProgressConcurrent(service, req) { users, completed ->
                        updateResults(users, startTime, completed)
                    }
                }.setUpCancellation()
            }
            PROGRESS_CHANNELS -> { // Showing progress with concurrency using channel
                launch(Dispatchers.Default) {
                    loadContributorsProgressChannels(service, req) { users, completed ->
                        updateResults(users, startTime, completed)
                    }
                }.setUpCancellation()
            }
            CHANNELS -> {  // Performing requests concurrently and showing progress
                launch(Dispatchers.Default) {
                    loadContributorsChannels(service, req) { users, completed ->
                        updateResults(users, startTime, completed)
                    }
                }.setUpCancellation()
            }
        }
    }

    enum class LoadingStatus { COMPLETED, CANCELED, IN_PROGRESS }

    private fun clearResults() {
        updateContributors(listOf())
        updateLoadingStatus(IN_PROGRESS)
        setActionsStatus(newLoadingEnabled = false)
    }

    private fun updateResults(
        users: List<User>,
        startTime: Long,
        completed: Boolean = true
    ) {
        updateContributors(users)
        updateLoadingStatus(if (completed) COMPLETED else IN_PROGRESS, startTime)
        if (completed) {
            setActionsStatus(newLoadingEnabled = true)
        }
    }

    fun updateLoadingStatus(
        status: LoadingStatus? = null,
        startTime: Long? = null
    ) {
        val time = if (startTime != null) {
            val time = System.currentTimeMillis() - startTime
            "${(time / 1000)}.${time % 1000 / 100} sec"
        } else ""

        val text = status?.let {
            "Loading status: " +
                    when (status) {
                        COMPLETED -> "completed in $time"
                        IN_PROGRESS -> "in progress $time"
                        CANCELED -> "canceled"
                    }
        } ?: ""

        setLoadingStatus(text, status == IN_PROGRESS)
    }

    private fun Job.setUpCancellation() {
        // make active the 'cancel' button
        setActionsStatus(newLoadingEnabled = false, cancellationEnabled = true)

        loadingJob = this

        // update the status after the loading job is completed
        launch {
            loadingJob?.join()
            loadingJob = null
            setActionsStatus(newLoadingEnabled = true)
        }
    }

    fun loadInitialParams() {
        launch {
            setParams(loadStoredParams())
        }
    }

    fun saveParams() {
        val params = getParams()
        if (params.password.isEmpty()) {
            removeStoredParams()
        } else {
            saveParams(params)
        }
    }

    fun getSelectedVariant(): Variant

    fun updateUsedVariant(usedVariant: Variant)

    fun updateContributors(users: List<User>)

    fun setLoadingStatus(text: String, iconRunning: Boolean)

    fun setActionsStatus(newLoadingEnabled: Boolean, cancellationEnabled: Boolean = false)

    fun addOnWindowClosingListener(listener: () -> Unit) // CLEARUP: is it necessary?

    fun setParams(params: Params)

    fun getParams(): Params

    fun getAppContext() : Context

    val manager: ParamsManager
        get() = ParamsManager(getAppContext())

    fun saveParams(params: Params) {
        launch {
            manager.saveParams(params)
        }
    }

    suspend fun loadStoredParams(): Params = coroutineScope {
        async {
            manager.getParamsOnce()
        }.await()
    }

    fun removeStoredParams() {
        launch {
            manager.removeParams()
        }
    }
}
