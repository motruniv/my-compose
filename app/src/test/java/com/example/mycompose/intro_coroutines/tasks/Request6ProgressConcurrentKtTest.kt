package com.example.mycompose.intro_coroutines.tasks

import com.example.mycompose.intro_coroutines.contributors.concurrentProgressResults
import org.junit.Test

class Request6ProgressConcurrentKtTest {

    @Test
    fun testLoadContributorsProgressConcurrent() {
        testLoadContributorsProgress(::loadContributorsProgressConcurrent, concurrentProgressResults)
    }
}