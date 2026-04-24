package com.example.mycompose.intro_coroutines.tasks

import com.example.mycompose.intro_coroutines.contributors.*

suspend fun loadContributorsSuspend(service: GitHubService, req: RequestData): Result<List<User>> {
    val repos = service
        .getOrgRepos(req.org)
        .also { logRepos(req, it) }
        .also { if (!it.isSuccessful) return Result.failure(getLoadingReposError(req.org)) }
        .bodyList()

    return Result.success(
        repos.flatMap { repo ->
            service
                .getRepoContributors(req.org, repo.name)
                .also { logUsers(repo, it) }
                .bodyList()
        }.aggregate()
    )
}
