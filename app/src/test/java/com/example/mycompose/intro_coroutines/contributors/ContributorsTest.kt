package com.example.mycompose.intro_coroutines.contributors

import android.annotation.SuppressLint
import ch.qos.logback.classic.Level
import com.example.mycompose.intro_coroutines.tasks.getLoadingReposError
import com.example.mycompose.test_utils.core.prn
import com.example.mycompose.test_utils.rules.LogLevelRule
import com.example.mycompose.test_utils.rules.MainDispatcherRule
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner

@SuppressLint("IgnoreWithoutReason")
@RunWith(ParameterizedRobolectricTestRunner::class)
class ContributorsTest(
    private val successfulLoading: Boolean,
    private val expectedContributorsCount: Int
) {

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "successfulLoading: {0}")
        fun data(): Collection<Array<Any>> {
            return listOf(
                arrayOf(true, ContributorsImpl.CONTRIBUTORS_COUNT),
                arrayOf(false, 0)
            )
        }
    }

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @get:Rule
    val logLevelRule = LogLevelRule(logLevel = Level.ERROR)

    @Before
    fun setUp() {
        mockkStatic("com.example.mycompose.intro_coroutines.tasks.RequestErrorsKt")
    }

    @After
    fun tearDown() {
        unmockkStatic("com.example.mycompose.intro_coroutines.tasks.RequestErrorsKt")
    }

    @Test
    fun testLoadBlocking() {
        testLoadContributors(Variant.BLOCKING)
    }

    @Test
    fun testLoadBackground() = runTest {
        prn("Start testLoadBackground()")
        val channel = Channel<String>()

        testLoadContributors(Variant.BACKGROUND) {
            (this@runTest as CoroutineScope).launch {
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
            (this@runTest as CoroutineScope).launch {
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
    fun testLoadProgressChannelFlow() {
        prn("Start testLoadProgressChannelFlow()")
        testLoadContributors(Variant.PROGRESS_CHANNEL_FLOW)
        prn("Finish testLoadProgressChannelFlow()")
    }

    @Test
    fun testLoadChannels() {
        prn("Start testLoadChannels()")
        testLoadContributors(Variant.CHANNELS)
        prn("Finish testLoadChannels()")
    }

    private fun testLoadContributors(
        loadVariant: Variant,
        onComplete: ContributorsImpl.() -> Unit = {}
    ) = runTest {
        ContributorsImpl(coroutineContext.job, loadVariant, successfulLoading) {
            Assert.assertEquals("Wrong count of loaded contributors", expectedContributorsCount, contributorsCount)
            verify(exactly = if (successfulLoading) 0 else 1) { getLoadingReposError(ContributorsImpl.ORG) }
            verify(inverse = successfulLoading) { getLoadingReposError(ContributorsImpl.ORG) } // This is equivalent to the previous line
            prn("All assertions passed")

            onComplete()
        }.run {
            loadContributors()
        }
    }

    private fun testLoadContributors_Alt( // This test function fails if the load variant does not use coroutines (BLOCKING, BACKGROUND, CALLBACKS)
        loadVariant: Variant,
        onComplete: ContributorsImpl.() -> Unit = {}
    ) = runTest {
        ContributorsImpl(coroutineContext.job, loadVariant, successfulLoading, onComplete).run { // Here, coroutineContext.job refers to this@runTest.coroutineContext.job
            val channel = Channel<String>()

            launch {
                coroutineScope {
                    this@run.job = coroutineContext.job // Here, coroutineContext.job refers to this@coroutineScope.coroutineContext.job
                    loadContributors()
                }
                channel.send("Finish of loadContributors()")
            }

            prn(channel.receive())
            channel.close()
            Assert.assertEquals("Wrong count of loaded contributors", expectedContributorsCount, contributorsCount)
            prn("All assertions passed")
        }
    }
}