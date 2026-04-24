package com.example.mycompose.intro_coroutines.tasks

import com.example.mycompose.intro_coroutines.contributors.MockGithubService
import com.example.mycompose.intro_coroutines.contributors.expectedError
import com.example.mycompose.intro_coroutines.contributors.expectedErrorResults
import com.example.mycompose.intro_coroutines.contributors.progressResults
import com.example.mycompose.intro_coroutines.contributors.testRequestData
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class Request6ProgressKtTest {

    @Test
    fun testProgress() = runTest {
        val startTime = currentTime
        var index = 0

        loadContributorsProgress(MockGithubService, testRequestData) { users, _, _ ->
            val expected = progressResults[index++]
            val time = currentTime - startTime

            Assert.assertEquals("Expected intermediate result after virtual ${expected.timeFromStart} ms:",
                expected.timeFromStart, time)
            Assert.assertEquals("Wrong intermediate result after $time:", expected.users, users)
        }
    }

    @Test
    fun testProgress2() {
        testLoadContributorsProgress(::loadContributorsProgress, progressResults)
    }

    @Test
    fun testLoadContributorsProgressError() {
        testLoadContributorsProgressError(::loadContributorsProgress, expectedErrorResults, expectedError)
    }
}