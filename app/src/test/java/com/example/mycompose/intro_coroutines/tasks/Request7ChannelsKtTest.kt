package com.example.mycompose.intro_coroutines.tasks

import com.example.mycompose.intro_coroutines.contributors.MockGithubService
import com.example.mycompose.intro_coroutines.contributors.MockGithubServiceError
import com.example.mycompose.intro_coroutines.contributors.User
import com.example.mycompose.intro_coroutines.contributors.concurrentProgressResults
import com.example.mycompose.intro_coroutines.contributors.expectedError
import com.example.mycompose.intro_coroutines.contributors.expectedErrorResults
import com.example.mycompose.intro_coroutines.contributors.testRequestData
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class Request7ChannelsKtTest {

    @Test
    fun testChannels() = runTest {
        val startTime = currentTime
        var index = 0

        loadContributorsChannels(MockGithubService, testRequestData) { users, _, _ ->
            val expected = concurrentProgressResults[index++]
            val time = currentTime - startTime

            Assert.assertEquals("Expected intermediate result after virtual ${expected.timeFromStart} ms:",
                expected.timeFromStart, time)
            Assert.assertEquals("Wrong intermediate result after $time:", expected.users, users)
        }
    }

    @Test
    fun testChannelsError() = runTest {
        loadContributorsChannels(MockGithubServiceError, testRequestData) { users, _, error ->
            val expectedResult = emptyList<User>()
            val expectedError = getLoadingReposError(testRequestData.org)

            Assert.assertEquals("Wrong result:", expectedResult, users)
            Assert.assertEquals("Wrong error message:", expectedError.message, error?.message)
        }
    }

    @Test
    fun testChannels2() {
        testLoadContributorsProgress(::loadContributorsChannels, concurrentProgressResults)
    }

    @Test
    fun testChannelsError2() {
        testLoadContributorsProgressError(::loadContributorsChannels, expectedErrorResults, expectedError)
    }
}