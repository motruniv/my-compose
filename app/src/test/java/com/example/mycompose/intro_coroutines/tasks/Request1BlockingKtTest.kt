package com.example.mycompose.intro_coroutines.tasks

import com.example.mycompose.intro_coroutines.contributors.MockGithubService
import com.example.mycompose.intro_coroutines.contributors.expectedResults
import com.example.mycompose.intro_coroutines.contributors.testRequestData
import org.junit.Assert
import org.junit.Test

class Request1BlockingKtTest {
    @Test
    fun testAggregation() {
        val users = loadContributorsBlocking(MockGithubService, testRequestData)
        Assert.assertEquals("List of contributors should be sorted " +
                "by the number of contributions in a descending order",
            expectedResults.users, users)
    }
}