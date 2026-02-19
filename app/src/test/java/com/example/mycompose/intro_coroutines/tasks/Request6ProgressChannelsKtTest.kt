package com.example.mycompose.intro_coroutines.tasks

import com.example.mycompose.intro_coroutines.contributors.concurrentProgressResults
import org.junit.Test

class Request6ProgressChannelsKtTest {

    @Test
    fun testLoadContributorsProgressChannels() {
        testLoadContributorsProgress(::loadContributorsProgressChannels, concurrentProgressResults)
    }
}