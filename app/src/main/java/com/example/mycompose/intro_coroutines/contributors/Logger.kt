package com.example.mycompose.intro_coroutines.contributors

import com.example.mycompose.common.core.log
import retrofit2.Response

fun logRepos(req: RequestData, response: Response<List<Repo>>) {
    val repos = response.body()
    if (!response.isSuccessful || repos == null) {
        log.error("Failed loading repos for ${req.org} with response: '${response.code()}: ${response.message()}'")
    }
    else {
        log.trace("${req.org}: loaded ${repos.size} repos")
    }
}

fun logUsers(repo: Repo, response: Response<List<User>>) {
    val users = response.body()
    if (!response.isSuccessful || users == null) {
        log.error("Failed loading contributors for ${repo.name} with response '${response.code()}: ${response.message()}'")
    }
    else {
        log.trace("${repo.name}: loaded ${users.size} contributors")
    }
}