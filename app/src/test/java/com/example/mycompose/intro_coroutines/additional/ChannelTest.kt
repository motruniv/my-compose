package com.example.mycompose.intro_coroutines.additional

import com.example.mycompose.test_utils.core.prn
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Test

class ChannelTest {

    @Test
    fun testWaitingForLongRunningTask() = runBlocking {
        prn("Start execution")
        val channel = Channel<String>()

        launch {
            delay(3000) // Long-running task simulation
            prn("Done")
            channel.send("Task finished")
        }

        prn("Wait for task finishing...")
        prn(channel.receive())
        channel.close()
        prn("Stop execution")
    }

    @Test
    fun testMonitoringLongRunningTask() = runTest {
        prn("Start execution")
        val channel = Channel<String>()

        launch {
            delay(3000) // Long-running task simulation
            prn("Done")
            channel.send("Task finished")
            channel.close()
        }

        (1..5).forEach { iteration ->
            delay(1000)

            val output = channel.tryReceive().run {
                if (!isClosed) {
                    getOrNull()
                } else {
                    "The channel is already closed"
                }
            }

            prn("Try #$iteration: $output")
        }

        prn("Stop execution")
    }

    @OptIn(DelicateCoroutinesApi::class)
    @Test
    fun testReceivingElementsFromChannelUntilItIsNotClosed(): Unit = runTest {
        val channel = Channel<String>()

        launch {
            while (!channel.isClosedForReceive) {
                val receivedMessage = channel.receiveCatching().getOrNull()
                receivedMessage?.let { prn("Received: $it") }
            }
        }

        coroutineScope {
            (1..3).forEach {
                launch {
                    delay(it * 1000L)
                    val message = "Task $it"
                    channel.send(message)
                    prn("Sent: $message")
                }
            }
        }

        prn("All tasks completed")
        channel.close()
    }

    @OptIn(DelicateCoroutinesApi::class)
    @Test
    fun testReceivingElementsFromChannelUntilItIsNotClosed_2(): Unit = runTest {
        val channel = Channel<String>()

        launch {
            coroutineScope {
                (1..3).forEach {
                    launch {
                        delay(it * 1000L)
                        val message = "Task $it"
                        channel.send(message)
                        prn("Sent: $message")
                    }
                }
            }

            prn("All tasks completed")
            channel.close()
        }

        while (!channel.isClosedForReceive) {
            val receivedMessage = channel.receiveCatching().getOrNull()
            receivedMessage?.let { prn("Received: $it") }
        }
    }

    @Test
    fun testReceivingElementsFromChannelFlow() = runTest {
        val flow = channelFlow {
            (1..3).forEach {
                launch {
                    delay(it * 1000L)
                    val message = "Task $it"
                    send(message)
                    prn("Sent: $message")
                }
            }
        }

        flow.collect { prn("Received: $it") }
        prn("All tasks completed")
    }
}