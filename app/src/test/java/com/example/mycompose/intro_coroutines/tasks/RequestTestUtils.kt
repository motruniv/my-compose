package com.example.mycompose.intro_coroutines.tasks

import com.example.mycompose.intro_coroutines.contributors.GitHubService
import com.example.mycompose.intro_coroutines.contributors.MockGithubService
import com.example.mycompose.intro_coroutines.contributors.MockGithubServiceError
import com.example.mycompose.intro_coroutines.contributors.RequestData
import com.example.mycompose.intro_coroutines.contributors.TestResults
import com.example.mycompose.intro_coroutines.contributors.User
import com.example.mycompose.intro_coroutines.contributors.testRequestData
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert

typealias LoadContributors = suspend (
    service: GitHubService,
    req: RequestData
) -> Result<List<User>>

@OptIn(ExperimentalCoroutinesApi::class)
fun testLoadContributors(
    loadContributors: LoadContributors,
    expectedTestResults: TestResults
) = runTest {
    val startTime = currentTime
    val result = loadContributors(MockGithubService, testRequestData)

    Assert.assertEquals("Wrong time from start",
        expectedTestResults.timeFromStart, currentTime - startTime)
    Assert.assertEquals("Wrong result",
        expectedTestResults.users, result.getOrNull())
    Assert.assertEquals("Wrong error message",
        null, result.exceptionOrNull()?.message)
}

@OptIn(ExperimentalCoroutinesApi::class)
fun testLoadContributorsError(
    loadContributors: LoadContributors,
    expectedTestResults: TestResults,
    expectedError: Throwable
) = runTest {
    val startTime = currentTime
    val result = loadContributors(MockGithubServiceError, testRequestData)

    Assert.assertEquals("Wrong time from start",
        expectedTestResults.timeFromStart, currentTime - startTime)
    Assert.assertEquals("Wrong result",
        expectedTestResults.users, result.getOrDefault(emptyList()))
    Assert.assertEquals("Wrong error message",
        expectedError.message, result.exceptionOrNull()?.message)
}

typealias LoadContributorsProgress = suspend (
    service: GitHubService,
    req: RequestData,
    updateResults: suspend (List<User>, completed: Boolean, error: Throwable?) -> Unit
) -> Unit

@OptIn(ExperimentalCoroutinesApi::class)
fun testLoadContributorsProgress(
    loadContributors: LoadContributorsProgress,
    expectedResults: List<TestResults>
) = runTest {
    val startTime = currentTime
    var index = 0

    loadContributors(MockGithubService, testRequestData) { users, _, _ ->
        val expected = expectedResults[index]
        if (index < expectedResults.size - 1) index++
        val time = currentTime - startTime

        Assert.assertEquals("Expected intermediate result after virtual ${expected.timeFromStart} ms:",
            expected.timeFromStart, time)
        Assert.assertEquals("Wrong intermediate result after $time:", expected.users, users)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
fun testLoadContributorsProgressError(
    loadContributors: LoadContributorsProgress,
    expectedTestResults: TestResults,
    expectedError: Throwable
) = runTest {
    val startTime = currentTime

    loadContributors(MockGithubServiceError, testRequestData) { users, _, error ->
        Assert.assertEquals("Wrong time from start",
            expectedTestResults.timeFromStart, currentTime - startTime)
        Assert.assertEquals("Wrong result", expectedTestResults.users, users)
        Assert.assertEquals("Wrong error message", expectedError.message, error?.message)
    }
}