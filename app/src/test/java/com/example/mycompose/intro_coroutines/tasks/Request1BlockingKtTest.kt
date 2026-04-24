package com.example.mycompose.intro_coroutines.tasks

import com.example.mycompose.intro_coroutines.contributors.MockGithubService
import com.example.mycompose.intro_coroutines.contributors.expectedError
import com.example.mycompose.intro_coroutines.contributors.expectedErrorResults
import com.example.mycompose.intro_coroutines.contributors.expectedResults
import com.example.mycompose.intro_coroutines.contributors.testRequestData
import org.junit.Assert
import org.junit.Test

class Request1BlockingKtTest {
    @Test
    fun testAggregation() {
        val usersResult = loadContributorsBlocking(MockGithubService, testRequestData)
        Assert.assertEquals("List of contributors should be sorted " +
                "by the number of contributions in a descending order",
            expectedResults.users, usersResult.getOrNull())
    }

    @Test
    fun testLoadContributorsBlocking() {
        // We are not simulating time execution for this request, so the expected time from start is 0
        val expectedTestResults = expectedResults.copy(timeFromStart = 0)

        testLoadContributors(::loadContributorsBlocking, expectedTestResults)
    }

    @Test
    fun testLoadContributorsBlockingError() {
        // We are not simulating time execution for this request, so the expected time from start is 0
        val expectedTestResults = expectedErrorResults.copy(timeFromStart = 0)

        testLoadContributorsError(::loadContributorsBlocking, expectedTestResults, expectedError)
    }
}