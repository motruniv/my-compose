package com.example.mycompose.intro_coroutines.contributors

import android.annotation.SuppressLint
import ch.qos.logback.classic.Level
import com.example.mycompose.test_utils.core.prn
import com.example.mycompose.test_utils.rules.LogLevelRule
import com.example.mycompose.test_utils.rules.MainDispatcherRule
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@SuppressLint("IgnoreWithoutReason")
class ContributorsTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @get:Rule
    val logLevelRule = LogLevelRule(logLevel = Level.OFF)

    @Test
    fun testLoadBlocking() {
        testLoadContributors(Variant.BLOCKING)
    }

    @Test
    fun testLoadBackground() = runTest {
        prn("Start testLoadBackground()")
        val channel = Channel<String>()

        testLoadContributors(Variant.BACKGROUND) {
            launch {
                channel.send("Loading finished")
            }
        }

        prn("Wait for contributors loading...")
        prn(channel.receive())
        channel.close()
        prn("Finish testLoadBackground()")
    }

    @Test
    fun testLoadCallbacks() = runTest {
        val channel = Channel<String>()

        testLoadContributors(Variant.CALLBACKS) {
            launch {
                channel.send("Loading finished")
            }
        }

        prn("Wait for contributors loading...")
        channel.receive()
        channel.close()
    }

    @Test
    fun testLoadSuspend() {
        testLoadContributors(Variant.SUSPEND)
    }

    @Test
    fun testLoadConcurrent() {
        testLoadContributors(Variant.CONCURRENT)
    }

    @Test
    fun testLoadNotCancellable() {
        testLoadContributors(Variant.NOT_CANCELLABLE)
    }

    @Test
    fun testLoadProgress() {
        prn("Start testLoadProgress()")
        testLoadContributors(Variant.PROGRESS)
        prn("Finish testLoadProgress()")
    }

    @Test
    fun testLoadProgressConcurrent() {
        prn("Start testLoadProgressConcurrent()")
        testLoadContributors(Variant.PROGRESS_CONCURRENT)
        prn("Finish testLoadProgressConcurrent()")
    }

    @Test
    fun testLoadProgressChannels() {
        prn("Start testLoadProgressChannels()")
        testLoadContributors(Variant.PROGRESS_CHANNELS)
        prn("Finish testLoadProgressChannels()")
    }

    @Test
    fun testLoadChannels() {
        prn("Start testLoadChannels()")
        testLoadContributors(Variant.CHANNELS)
        prn("Finish testLoadChannels()")
    }

    private fun testLoadContributors(
        loadVariant: Variant,
        onComplete: () -> Unit = {}
    ) = runTest {
        ContributorsImpl(coroutineContext.job, loadVariant, onComplete).run {
            loadContributors()
        }
    }
}

