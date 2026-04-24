package com.example.mycompose.intro_coroutines.tasks

import com.example.mycompose.common.core.log
import com.example.mycompose.intro_coroutines.contributors.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*
import java.util.concurrent.CountDownLatch
import kotlin.concurrent.thread

fun loadContributorsCallbacks(service: GitHubService, req: RequestData, updateResults: (List<User>, error: Throwable?) -> Unit) {
    service.getOrgReposCall(req.org).onResponse { responseRepos ->
        if (responseRepos == null) {
            updateResults(emptyList(), getUnexpectedError())
            return@onResponse
        }

        logRepos(req, responseRepos)

        if (!responseRepos.isSuccessful) {
            updateResults(emptyList(), getLoadingReposError(req.org))
            return@onResponse
        }

        thread {
            val repos = responseRepos.bodyList()
            val allUsers = Collections.synchronizedList(mutableListOf<User>())
            val countDownLatch = CountDownLatch(repos.size)
            for (repo in repos) {
                service.getRepoContributorsCall(req.org, repo.name).onResponse { responseUsers ->
                    if (responseUsers != null) {
                        logUsers(repo, responseUsers)
                        val users = responseUsers.bodyList()
                        allUsers += users
                    }

                    countDownLatch.countDown()
                }
            }
            countDownLatch.await()
            updateResults(allUsers.aggregate(), null)
        }
    }
}

inline fun <T> Call<T>.onResponse(crossinline callback: (Response<T>?) -> Unit) {
    enqueue(object : Callback<T> {
        override fun onResponse(call: Call<T>, response: Response<T>) {
            callback(response)
        }

        override fun onFailure(call: Call<T>, t: Throwable) {
            log.error("Call failed", t)
            callback(null)
        }
    })
}
