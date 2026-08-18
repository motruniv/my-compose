package com.example.mycompose.intro_coroutines.tasks

import com.example.mycompose.intro_coroutines.contributors.concurrentProgressResults
import com.example.mycompose.intro_coroutines.contributors.expectedError
import com.example.mycompose.intro_coroutines.contributors.expectedErrorResults
import org.junit.Test

class Request6ProgressChannelFlowKtTest {

    @Test
    fun testLoadContributorsProgressChannelFlow() {
        testLoadContributorsProgress(::loadContributorsProgressChannelFlow, concurrentProgressResults)
    }

    @Test
    fun testLoadContributorsProgressChannelFlowError() {
        testLoadContributorsProgressError(::loadContributorsProgressChannelFlow, expectedErrorResults, expectedError)
    }
}