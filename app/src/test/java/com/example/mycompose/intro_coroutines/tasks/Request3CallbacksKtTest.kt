package com.example.mycompose.intro_coroutines.tasks

import com.example.mycompose.common.core.log
import com.example.mycompose.intro_coroutines.contributors.MockGithubService
import com.example.mycompose.intro_coroutines.contributors.MockGithubServiceError
import com.example.mycompose.intro_coroutines.contributors.User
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

        loadContributorsCallbacks(MockGithubService, testRequestData) { users, error ->
            println(users)
            log("$users")
            logger.info("$users")
            
            Assert.assertEquals(
                "Wrong result for 'loadContributorsCallbacks'",
                expectedResults.users, users
            )

            countDownLatch.countDown()
        }

        countDownLatch.await() // Awaits the finishing callback of loadContributorsCallbacks() in another thread
    }

    @Test
    fun testDataLoadFailed() {
        val countDownLatch = CountDownLatch(1)
        log("Start loadContributorsCallbacks()")

        loadContributorsCallbacks(MockGithubServiceError, testRequestData) { users, error ->
            val expectedResult = emptyList<User>()
            val expectedError = getLoadingReposError(testRequestData.org)

            logger.info("users = $users, error = $error")

            Assert.assertEquals(
                "Wrong result for 'loadContributorsCallbacks'",
                expectedResult, users
            )

            Assert.assertEquals(
                "Wrong error message for 'loadContributorsCallbacks'",
                expectedError.message, error?.message
            )

            countDownLatch.countDown()
        }

        countDownLatch.await() // Awaits the finishing callback of loadContributorsCallbacks() in another thread
    }
}
