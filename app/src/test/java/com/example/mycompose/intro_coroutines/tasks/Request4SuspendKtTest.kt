package com.example.mycompose.intro_coroutines.tasks

import com.example.mycompose.intro_coroutines.contributors.MockGithubService
import com.example.mycompose.intro_coroutines.contributors.expectedError
import com.example.mycompose.intro_coroutines.contributors.expectedErrorResults
import com.example.mycompose.intro_coroutines.contributors.expectedResults
import com.example.mycompose.intro_coroutines.contributors.testRequestData
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class Request4SuspendKtTest {

    @Test
    fun testSuspend() = runTest {
        val startTime = currentTime
        val result = loadContributorsSuspend(MockGithubService, testRequestData)

        Assert.assertEquals("Wrong result for 'loadContributorsSuspend'", expectedResults.users, result.getOrNull())

        val totalTime = currentTime - startTime
        Assert.assertEquals(
            "The calls run consequently," +
                    "so the total virtual time should be 4000 ms: ",
            expectedResults.timeFromStart, totalTime
        )
    }

    @Test
    fun testLoadContributorsSuspend() {
        testLoadContributors(::loadContributorsSuspend, expectedResults)
    }

    @Test
    fun testLoadContributorsSuspendError() {
        testLoadContributorsError(::loadContributorsSuspend, expectedErrorResults, expectedError)
    }
}
