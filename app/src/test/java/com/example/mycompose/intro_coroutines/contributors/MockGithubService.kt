package com.example.mycompose.intro_coroutines.contributors

import kotlinx.coroutines.delay
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Call
import retrofit2.Response
import retrofit2.mock.Calls

object MockGithubService : GitHubService {
    override fun getOrgReposCall(org: String): Call<List<Repo>> {
        return Calls.response(repos)
    }

    override fun getRepoContributorsCall(owner: String, repo: String): Call<List<User>> {
        return Calls.response(reposMap.getValue(repo).users)
    }

    override suspend fun getOrgRepos(org: String): Response<List<Repo>> {
        delay(reposDelay)
        return Response.success(repos)
    }

    override suspend fun getRepoContributors(owner: String, repo: String): Response<List<User>> {
        val testRepo = reposMap.getValue(repo)
        delay(testRepo.delay)
        return Response.success(testRepo.users)
    }
}

object MockGithubServiceError : GitHubService {
    override fun getOrgReposCall(org: String): Call<List<Repo>> {
        return Calls.response(createResponseError())
    }

    override fun getRepoContributorsCall(owner: String, repo: String): Call<List<User>> {
        return Calls.response(createResponseError())
    }

    override suspend fun getOrgRepos(org: String): Response<List<Repo>> {
        delay(errorDelay)
        return createResponseError()
    }

    override suspend fun getRepoContributors(owner: String, repo: String): Response<List<User>> {
        delay(errorDelay)
        return createResponseError()
    }

    private fun <T> createResponseError() = Response.error<T>(404, "".toResponseBody())
}