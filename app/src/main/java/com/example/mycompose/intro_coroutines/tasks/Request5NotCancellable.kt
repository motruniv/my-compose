package com.example.mycompose.intro_coroutines.tasks

import com.example.mycompose.common.core.log
import com.example.mycompose.intro_coroutines.contributors.*
import kotlinx.coroutines.*

@OptIn(DelicateCoroutinesApi::class)
suspend fun loadContributorsNotCancellable(
    service: GitHubService,
    req: RequestData
): Result<List<User>> {
    val repos = service
        .getOrgRepos(req.org)
        .also { logRepos(req, it) }
        .also { if (!it.isSuccessful) return Result.failure(getLoadingReposError(req.org)) }
        .bodyList()

    val deferreds: List<Deferred<List<User>>> = repos.map { repo ->
        GlobalScope.async(Dispatchers.Default) {
            log("Starting loading for ${repo.name}")
            delay(3000)

            service
                .getRepoContributors(req.org, repo.name)
                .also { logUsers(repo, it) }
                .bodyList()
        }
    }

    return Result.success(deferreds.awaitAll().flatten().aggregate())
}