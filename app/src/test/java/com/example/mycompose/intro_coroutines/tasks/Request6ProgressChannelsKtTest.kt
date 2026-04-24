package com.example.mycompose.intro_coroutines.tasks

import com.example.mycompose.intro_coroutines.contributors.concurrentProgressResults
import com.example.mycompose.intro_coroutines.contributors.expectedError
import com.example.mycompose.intro_coroutines.contributors.expectedErrorResults
import org.junit.Test

class Request6ProgressChannelsKtTest {

    @Test
    fun testLoadContributorsProgressChannels() {
        testLoadContributorsProgress(::loadContributorsProgressChannels, concurrentProgressResults)
    }

    @Test
    fun testLoadContributorsProgressChannelsError() {
        testLoadContributorsProgressError(::loadContributorsProgressChannels, expectedErrorResults, expectedError)
    }
}