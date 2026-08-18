package com.example.mycompose.intro_coroutines.tasks

import com.example.mycompose.common.core.log
import com.example.mycompose.intro_coroutines.contributors.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.channelFlow

/**
 * Show progress with concurrency using channelFlow()
 */
suspend fun loadContributorsProgressChannelFlow(
    service: GitHubService,
    req: RequestData,
    updateResults: suspend (List<User>, Boolean, Throwable?) -> Unit
): Unit = coroutineScope {
    val reposResult = loadRepos(service, req)

    val allUsers = reposResult.getOrNull()?.let { loadUsers(service, req.org, it, updateResults) }
        ?: emptyList()

    updateResults(allUsers, true, reposResult.exceptionOrNull())
}

private suspend fun loadUsers(
    service: GitHubService,
    owner: String,
    repos: List<Repo>,
    updateResults: suspend (List<User>, Boolean, Throwable?) -> Unit
): List<User> = coroutineScope {
    var allUsers = emptyList<User>()

    if (repos.isNotEmpty()) {
        val flow = channelFlow {
            repos.forEach { repo ->
                launch {
                    val users = service
                        .getRepoContributors(owner, repo.name)
                        .also { logUsers(repo, it) }
                        .bodyList()

                    channel.send(users)
                }
            }
        }

        flow.collect { receivedUsers ->
            allUsers = (allUsers + receivedUsers).aggregate()
            updateResults(allUsers, false, null)
        }

        log("All contributors are loaded")
    }

    allUsers
}