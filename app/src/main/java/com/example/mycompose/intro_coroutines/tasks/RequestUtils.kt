package com.example.mycompose.intro_coroutines.tasks

import com.example.mycompose.intro_coroutines.contributors.GitHubService
import com.example.mycompose.intro_coroutines.contributors.Repo
import com.example.mycompose.intro_coroutines.contributors.RequestData
import com.example.mycompose.intro_coroutines.contributors.logRepos

suspend fun loadRepos(service: GitHubService, req: RequestData): Result<List<Repo>> {
    return service.getOrgRepos(req.org)
        .also { logRepos(req, it) }
        .let {
            if (it.isSuccessful) Result.success(it.bodyList())
            else Result.failure(getLoadingReposError(req.org))
        }
}