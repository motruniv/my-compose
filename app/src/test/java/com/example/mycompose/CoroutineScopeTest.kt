package com.example.mycompose

import com.example.mycompose.test_utils.core.prn
import com.example.mycompose.test_utils.rules.MainDispatcherRule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import java.lang.Thread.sleep
import kotlin.concurrent.thread
import kotlin.coroutines.CoroutineContext

class CoroutineScopeTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun testRunner() = runTest {
        prn("Start testRunner()")
        val channel = Channel<String>()

        testMyRunner {
            prn("Before launch()")

            (this@runTest as CoroutineScope).launch { // Solves the problem of running code inside the launch() according to the AI recommendation
                prn("Inside launch()")
                channel.send("Runner finished")
            }
        }

        prn("Wait ...")
        prn(channel.receive())
        channel.close()
        prn("Finish testRunner()")
    }

    private fun testMyRunner(block: MyRunnerImpl.() -> Unit = {}) = runTest {
        MyRunnerImpl(coroutineContext.job) { block() }.run {
            toRun()
        }
    }

    interface MyRunner : CoroutineScope {

        val job: Job

        override val coroutineContext: CoroutineContext
            get() = job + Dispatchers.Main

        fun toRun() {
            thread {
                sleep(1000)
                execute()
            }
        }

        fun execute()
    }

    class MyRunnerImpl(
        override var job: Job = Job(),
        val block: MyRunnerImpl.() -> Unit = {}
    ) : MyRunner {

        override fun execute() {
            block()
        }
    }
}