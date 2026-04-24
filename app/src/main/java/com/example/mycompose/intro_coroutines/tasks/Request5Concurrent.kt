package com.example.mycompose.intro_coroutines.tasks

import com.example.mycompose.common.core.log
import com.example.mycompose.intro_coroutines.contributors.*
import kotlinx.coroutines.*

suspend fun loadContributorsConcurrent(
    service: GitHubService,
    req: RequestData
): Result<List<User>> = coroutineScope loadCoroutine@{
    val repos = service
        .getOrgRepos(req.org)
        .also { logRepos(req, it) }
        .also { if (!it.isSuccessful) return@loadCoroutine Result.failure(getLoadingReposError(req.org)) }
        .bodyList()

    val deferreds: List<Deferred<List<User>>> = repos.map { repo ->
        async {
            log("Starting loading for ${repo.name}")
//            delay(3000) // This delay can be used to check the cancellation of contributors loading, but it causes the unit test to fail.

            service
                .getRepoContributors(req.org, repo.name)
                .also { logUsers(repo, it) }
                .bodyList()
        }
    }

    Result.success(deferreds.awaitAll().flatten().aggregate())
}