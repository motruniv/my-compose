package com.example.mycompose.intro_coroutines.tasks

fun getLoadingReposError(org: String): Throwable = Throwable("failed loading repos for $org")

fun getLoadingUsersError(repo: String): Throwable = Throwable("failed loading contributors for $repo")

fun getUnexpectedError(): Throwable = Throwable("unexpected error")