package com.example.mycompose.intro_coroutines.tasks

import com.example.mycompose.intro_coroutines.contributors.GitHubService
import com.example.mycompose.intro_coroutines.contributors.MockGithubService
import com.example.mycompose.intro_coroutines.contributors.RequestData
import com.example.mycompose.intro_coroutines.contributors.TestResults
import com.example.mycompose.intro_coroutines.contributors.User
import com.example.mycompose.intro_coroutines.contributors.testRequestData
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert

typealias LoadContributorsProgress = suspend (
    service: GitHubService,
    req: RequestData,
    updateResults: suspend (List<User>, completed: Boolean) -> Unit
) -> Unit

@OptIn(ExperimentalCoroutinesApi::class)
fun testLoadContributorsProgress(
    loadContributors: LoadContributorsProgress,
    expectedResults: List<TestResults>
) = runTest {
    val startTime = currentTime
    var index = 0

    loadContributors(MockGithubService, testRequestData) { users, _ ->
        val expected = expectedResults[index]
        if (index < expectedResults.size - 1) index++
        val time = currentTime - startTime

        Assert.assertEquals("Expected intermediate result after virtual ${expected.timeFromStart} ms:",
            expected.timeFromStart, time)
        Assert.assertEquals("Wrong intermediate result after $time:", expected.users, users)
    }
}
