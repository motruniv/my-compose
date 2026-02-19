package com.example.mycompose.intro_coroutines.contributors

import android.annotation.SuppressLint
import com.example.mycompose.common.core.log
import com.example.mycompose.intro_coroutines.contributors.Contributors.LoadingStatus.*
import com.example.mycompose.intro_coroutines.contributors.Variant.*
import kotlinx.coroutines.*
import com.example.mycompose.intro_coroutines.tasks.*
//import java.awt.event.ActionListener  // FIXME: delete
//import javax.swing.SwingUtilities  // FIXME: delete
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
    CHANNELS          // Request7Channels
}

interface Contributors: CoroutineScope {

    val job: Job
    var loadingJob: Job?

    override val coroutineContext: CoroutineContext
        get() = job + Dispatchers.Main

    fun init() {
        // Start a new loading on 'load' click
/* // FIXME: Delete because it should not be used this way. This logic is moved to the onLoadContributorsRequest() function
        addLoadListener {
            saveParams()
            loadContributors()
        }
*/

        // Save preferences and exit on closing the window
        addOnWindowClosingListener {
            job.cancel()
            saveParams()
            exitProcess(0)
        }

        // Load stored params (user & password values)
        loadInitialParams()
    }

    fun onLoadContributorsRequest() {
        log("onLoadContributorsRequest()")
        saveParams()
        loadContributors()
    }

    // FIXME: move it to the ContributorsViewModel
    @SuppressLint("NewApi")
    fun loadContributors() {
        val (username, password, org, _) = getParams()
        val req = RequestData(username, password, org)

        clearResults()
        val service = createGitHubService(req.username, req.password)

        val startTime = System.currentTimeMillis()

        log("Loading variant: ${getSelectedVariant()}")
        when (getSelectedVariant()) {
            BLOCKING -> { // Blocking UI thread
                val users = loadContributorsBlocking(service, req)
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

    private enum class LoadingStatus { COMPLETED, CANCELED, IN_PROGRESS }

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

    private fun updateLoadingStatus(
        status: LoadingStatus,
        startTime: Long? = null
    ) {
        val time = if (startTime != null) {
            val time = System.currentTimeMillis() - startTime
            "${(time / 1000)}.${time % 1000 / 100} sec"
        } else ""

        val text = "Loading status: " +
                when (status) {
                    COMPLETED -> "completed in $time"
                    IN_PROGRESS -> "in progress $time"
                    CANCELED -> "canceled"
                }
        setLoadingStatus(text, status == IN_PROGRESS)
    }

    private fun Job.setUpCancellation() {
        // make active the 'cancel' button
        setActionsStatus(newLoadingEnabled = false, cancellationEnabled = true)

        loadingJob = this

/* // FIXME: delete. This logic is moved to the onCancelLoading() function
        // cancel the loading job if the 'cancel' button was clicked
        val listener = ActionListener {
            loadingJob.cancel()
            updateLoadingStatus(CANCELED)
        }
        addCancelListener(listener)
*/

        // update the status and remove the listener after the loading job is completed
        launch {
            loadingJob?.join()
            loadingJob = null
            setActionsStatus(newLoadingEnabled = true)
//            removeCancelListener(listener) // FIXME: delete
        }
    }

    /** Cancel the loading job if the 'cancel' button was clicked */
    fun onCancelLoading() {
        log("onCancelLoading()")
        loadingJob?.cancel()
        loadingJob = null
        updateLoadingStatus(CANCELED)
    }

    fun loadInitialParams() {
        setParams(loadStoredParams())
    }

    fun saveParams() {
        val params = getParams()
        if (params.username.isEmpty() && params.password.isEmpty()) {
            removeStoredParams()
        }
        else {
            saveParams(params)
        }
    }

    fun getSelectedVariant(): Variant

    fun updateContributors(users: List<User>)

    fun setLoadingStatus(text: String, iconRunning: Boolean)

    fun setActionsStatus(newLoadingEnabled: Boolean, cancellationEnabled: Boolean = false)

//    fun addCancelListener(listener: ActionListener) // FIXME: delete

//    fun removeCancelListener(listener: ActionListener) // FIXME: delete

    fun addLoadListener(listener: () -> Unit)

    fun addOnWindowClosingListener(listener: () -> Unit)

    fun setParams(params: Params)

    fun getParams(): Params
}
