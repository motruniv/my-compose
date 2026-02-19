package com.example.mycompose.intro_coroutines.tasks

import com.example.mycompose.common.core.log
import com.example.mycompose.intro_coroutines.contributors.*
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel

/**
 * Show progress with concurrency using channel
 */
@OptIn(DelicateCoroutinesApi::class)
suspend fun loadContributorsProgressChannels(
    service: GitHubService,
    req: RequestData,
    updateResults: suspend (List<User>, Boolean) -> Unit
) = coroutineScope {
    val repos = service
        .getOrgRepos(req.org)
        .also { logRepos(req, it) }
        .bodyList()

    val channel = Channel<List<User>>()

    launch {
        coroutineScope {
            repos.forEach { repo ->
                launch {
                    val users = service
                        .getRepoContributors(req.org, repo.name)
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
            updateResults(allUsers, false)
        }
    }

    updateResults(allUsers, true)
}