package com.example.mycompose.intro_coroutines.tasks

import com.example.mycompose.intro_coroutines.contributors.*
import retrofit2.Response

fun loadContributorsBlocking(service: GitHubService, req: RequestData): Result<List<User>> {
    val repos = service
        .getOrgReposCall(req.org)
        .execute() // Executes request and blocks the current thread
        .also { logRepos(req, it) }
        .also { if (!it.isSuccessful) return Result.failure(getLoadingReposError(req.org)) }
        .body() ?: emptyList()

    return Result.success(
        repos.flatMap { repo ->
            service
                .getRepoContributorsCall(req.org, repo.name)
                .execute() // Executes request and blocks the current thread
                .also { logUsers(repo, it) }
                .bodyList()
        }.aggregate()
    )
}

fun <T> Response<List<T>>.bodyList(): List<T> {
    return body() ?: emptyList()
}