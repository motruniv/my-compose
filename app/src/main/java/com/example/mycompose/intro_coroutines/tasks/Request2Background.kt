package com.example.mycompose.intro_coroutines.tasks

import com.example.mycompose.intro_coroutines.contributors.*
import kotlin.concurrent.thread

fun loadContributorsBackground(service: GitHubService, req: RequestData, updateResults: (Result<List<User>>) -> Unit) {
    thread {
        updateResults(loadContributorsBlocking(service, req))
    }
}