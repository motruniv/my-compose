package com.example.mycompose.intro_coroutines.tasks

import com.example.mycompose.intro_coroutines.contributors.*
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Show progress with concurrency using shared state
 */
suspend fun loadContributorsProgressConcurrent(
    service: GitHubService,
    req: RequestData,
    updateResults: suspend (List<User>, Boolean, Throwable?) -> Unit
) = coroutineScope loadCoroutine@{
    val repos = service
        .getOrgRepos(req.org)
        .also { logRepos(req, it) }
        .also {
            if (!it.isSuccessful) {
                updateResults(emptyList(), true, getLoadingReposError(req.org))
                return@loadCoroutine
            }
        }
        .bodyList()

    var loadedRepos = 0
    var allUsers = emptyList<User>()
    val mutex = Mutex()

    repos.forEach { repo ->
        launch {
            val users = service
                .getRepoContributors(req.org, repo.name)
                .also { logUsers(repo, it) }
                .bodyList()

            mutex.withLock {
                loadedRepos++
                allUsers = (allUsers + users).aggregate()
                updateResults(allUsers, loadedRepos == repos.size, null)
            }
        }
    }
}