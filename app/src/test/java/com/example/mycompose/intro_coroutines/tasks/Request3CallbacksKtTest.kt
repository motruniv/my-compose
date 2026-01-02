package com.example.mycompose.intro_coroutines.tasks

import com.example.mycompose.common.core.log
import com.example.mycompose.intro_coroutines.contributors.MockGithubService
import com.example.mycompose.intro_coroutines.contributors.expectedResults
import com.example.mycompose.intro_coroutines.contributors.testRequestData
import org.junit.Assert
import org.junit.Test
import org.slf4j.LoggerFactory
import java.util.concurrent.CountDownLatch

class Request3CallbacksKtTest {

    private val logger = LoggerFactory.getLogger("UNIT_TEST")

    @Test
    fun testDataIsLoaded() {
        val countDownLatch = CountDownLatch(1)
        log("Start loadContributorsCallbacks()")

        loadContributorsCallbacks(MockGithubService, testRequestData) {
            println(it)
            log("$it")
            logger.info("$it")
            
            Assert.assertEquals(
                "Wrong result for 'loadContributorsCallbacks'",
                expectedResults.users, it
            )

            countDownLatch.countDown()
        }

        countDownLatch.await() // Awaits the finishing callback of loadContributorsCallbacks() in another thread
    }
}
