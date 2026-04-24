package com.example.mycompose.intro_coroutines.tasks

import com.example.mycompose.intro_coroutines.contributors.MockGithubService
import com.example.mycompose.intro_coroutines.contributors.expectedConcurrentResults
import com.example.mycompose.intro_coroutines.contributors.expectedError
import com.example.mycompose.intro_coroutines.contributors.expectedErrorResults
import com.example.mycompose.intro_coroutines.contributors.testRequestData
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class Request5ConcurrentKtTest {

    @Test
    fun testConcurrent() = runTest {
        val startTime = currentTime
        val result = loadContributorsConcurrent(MockGithubService, testRequestData)

        Assert.assertEquals("Wrong result for 'loadContributorsConcurrent'", expectedConcurrentResults.users, result.getOrNull())

        val totalTime = currentTime - startTime
        Assert.assertEquals(
            "The calls run concurrently, so the total virtual time should be 2200 ms: " +
                    "1000 ms for repos request plus max(1000, 1200, 800) = 1200 ms for concurrent contributors requests)",
            expectedConcurrentResults.timeFromStart, totalTime
        )
    }

    @Test
    fun testLoadContributorsConcurrent() {
        testLoadContributors(::loadContributorsConcurrent, expectedConcurrentResults)
    }

    @Test
    fun testLoadContributorsConcurrentError() {
        testLoadContributorsError(::loadContributorsConcurrent, expectedErrorResults, expectedError)
    }
}