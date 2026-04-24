package com.example.mycompose.intro_coroutines.tasks

import com.example.mycompose.intro_coroutines.contributors.concurrentProgressResults
import com.example.mycompose.intro_coroutines.contributors.expectedError
import com.example.mycompose.intro_coroutines.contributors.expectedErrorResults
import org.junit.Test

class Request6ProgressConcurrentKtTest {

    @Test
    fun testLoadContributorsProgressConcurrent() {
        testLoadContributorsProgress(::loadContributorsProgressConcurrent, concurrentProgressResults)
    }

    @Test
    fun testLoadContributorsProgressConcurrentError() {
        testLoadContributorsProgressError(::loadContributorsProgressConcurrent, expectedErrorResults, expectedError)
    }
}