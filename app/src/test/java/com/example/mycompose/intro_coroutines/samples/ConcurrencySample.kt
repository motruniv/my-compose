package com.example.mycompose.intro_coroutines.samples

import kotlinx.coroutines.*
import org.junit.Test

class ConcurrencySampleTest {

    @Test
    fun main() = runBlocking {
        val deferred: Deferred<Int> = async(Dispatchers.Default) {
            loadData()
        }
        log("waiting...")
        log(deferred.await())
    }

    private suspend fun loadData(): Int {
        log("loading...")
        delay(1000L)
        log("loaded!")
        return 42
    }
}