package com.example.mycompose.intro_coroutines.tasks

import com.example.mycompose.common.core.log
import com.example.mycompose.intro_coroutines.contributors.*
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel

/**
 * Show progress with concurrency using channel
 */
suspend fun loadContributorsProgressChannels(
    service: GitHubService,
    req: RequestData,
    updateResults: suspend (List<User>, Boolean, Throwable?) -> Unit
) = coroutineScope {
    val reposResult = service
        .getOrgRepos(req.org)
        .also { logRepos(req, it) }
        .let {
            if (it.isSuccessful) Result.success(it.bodyList())
            else Result.failure(getLoadingReposError(req.org))
        }

    val allUsers = reposResult.getOrNull()?.let { loadUsers(service, req.org, it, updateResults) }
        ?: emptyList()

    updateResults(allUsers, true, reposResult.exceptionOrNull())
}

@OptIn(DelicateCoroutinesApi::class)
private suspend fun loadUsers(
    service: GitHubService,
    owner: String,
    repos: List<Repo>,
    updateResults: suspend (List<User>, Boolean, Throwable?) -> Unit
): List<User> = coroutineScope {
    val channel = Channel<List<User>>()

    launch {
        coroutineScope {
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

        log("All contributors are loaded")
        channel.close()
    }

    var allUsers = emptyList<User>()

    while (!channel.isClosedForReceive) {
        channel.receiveCatching().getOrNull()?.let { receivedUsers ->
            allUsers = (allUsers + receivedUsers).aggregate()
            updateResults(allUsers, false, null)
        }
    }

    allUsers
}