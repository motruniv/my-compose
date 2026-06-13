package com.example.mycompose

import ch.qos.logback.classic.Level
import com.example.mycompose.test_utils.core.AtomicString
import com.example.mycompose.test_utils.core.prn
import com.example.mycompose.test_utils.core.prnt
import com.example.mycompose.test_utils.rules.LogLevelRule
import com.example.mycompose.utils.DateTimeUtils
import com.example.mycompose.utils.INTERNATIONAL_TIME_FORMATTER_MILLIS
import com.google.common.truth.Truth.assertThat
import kotlinx.collections.immutable.*
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.*
import kotlinx.coroutines.channels.Channel.Factory.BUFFERED
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.selects.select
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.joda.time.DateTime
import org.junit.Assert
import org.junit.Rule
import org.junit.Test
import java.io.IOException
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.coroutineContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.random.Random
import kotlin.random.nextInt
import kotlin.system.measureTimeMillis
import kotlin.test.assertFailsWith
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class, DelicateCoroutinesApi::class)
class LearningCoroutinesTest {

    @get:Rule
    val logLevelRule = LogLevelRule(loggerName = UNIT_TEST_TAG, logLevel = Level.ALL)

    //region Misc

    @Test
    fun testCoroutines_01() {
        runBlocking {
            launch { // launch a new coroutine and continue
                delay(1000L) // non-blocking delay for 1 second (default time unit is ms)
//                sleep(1000L) // this is BLOCKING delay
                println("World!") // print after delay
            }

            println("Hello") // main coroutine continues while a previous one is delayed
        }
    }

    @Test
    fun testCoroutines_01_proveSleepIsBlocking() {
        val singleThreadDispatcher = Executors.newSingleThreadExecutor().asCoroutineDispatcher()
        Dispatchers.setMain(singleThreadDispatcher)

        runBlocking(context = Dispatchers.Main) {
            launch { // launch a new coroutine and continue
//                delay(1000L) // non-blocking delay for 1 second (default time unit is ms)
                sleep(1000L) // this is BLOCKING delay
                log("World!") // print after delay
            }

            delay(500L)
            log("Hello") // main coroutine continues while a previous one is delayed
        }

        Dispatchers.resetMain()
    }

    fun sleep(millis: Long) {
        try {
            Thread.sleep(millis)
        } catch (ignore: InterruptedException) {
        }
    }

    @Test
    fun testCoroutines_01_b() {
        runBlocking {
            val job = GlobalScope.launch { // launch a new coroutine and continue
                delay(1000L) // non-blocking delay for 1 second (default time unit is ms)
                println("World!") // print after delay
            }

            println("Hello") // main coroutine continues while a previous one is delayed
            job.join() /// Since runBlocking() doesn't control GlobalScope, we have to manually wait for GlobalScope.launch() to complete to print "World!".
        }
    }

    @Test
    fun testCoroutines_02() {
        runBlocking {
            coroutineScope {
                // coroutineScope() function returns as soon as the given block and all its children coroutines are completed.
                // Therefore, it first prints "World!", then "Hello".
//                launch {
                delay(1000L)
                println("World!") // print after delay
//                }
            }

            println("Hello")
        }
    }

    @Test
    fun testCoroutines_03() = runBlocking {
        doWorld()
        println("Done")
    }

    // Concurrently executes both sections
    private suspend fun doWorld() = coroutineScope {
        launch {
            delay(2000L)
            println("World 2")
        }

        launch {
            delay(1000L)
            println("World 1")
        }

        println("Hello")
    }

    @Test
    fun testLotOfCoroutines() = runBlocking {
        repeat(50_000) { // launch a lot of coroutines
            launch {
                delay(5000L)
                print(".")
            }
        }
    }

    @Test
    fun testLotOfThreads() = /// This test was not completed within 35 minutes
        repeat(50_000) { // launch a lot of parallel tasks
            thread {
                Thread.sleep(5000L)
                print(".")
            }
        }

    @Test
    fun testAwait() = runBlocking {
//        val cs: BlockingCoroutine

        println("Inside runBlocking(): $this")

        val deferred: Deferred<Int> =
            async {
                println("Inside async(): $this")
                delay(1000L)
                val temp = (1..10).random()
                println("Generated value: $temp")
                temp
            }

        println("Do some work while a value is generated")
        delay(2000L)
        println("Some work is done")
        val genValue = deferred.await()
        println("Final result: ${genValue * genValue}")
    }

    @Test
    fun testAwaitAll() = runBlocking {
        val deferreds: List<Deferred<Int>> = (1..3).map {
            async {
                delay(1000L * it)
                println("Loading $it")
                it
            }
        }

        val sum = deferreds.awaitAll().sum()
        println("$sum")
    }

    @Test
    fun testWithContext() = runBlocking {
        withContext(Dispatchers.Default) { /// is analog for launch(context) { ... }.join()
            delay(1000L) /// BLOCKING delay for 1 second
            println("World!") // print after delay
        }

        println("Hello") // print after "World!"
    }

    /**
     * The output of this test is the following:
     *
     * [Test worker @coroutine#1] Start test
     * [Test worker @coroutine#4] A1
     * [Test worker @coroutine#4] B1
     * [Test worker @coroutine#2] A done
     * [Test worker @coroutine#3] B done
     * [Test worker @coroutine#4] A2
     */
    @Test
    fun testChannel(): Unit = runBlocking {
        log("Start test")
        val channel = Channel<String>()

        launch {
            channel.send("A1")
            channel.send("A2")
            log("A done")
        }

        launch {
            channel.send("B1")
            log("B done")
        }

        launch {
            repeat(3) {
                val x = channel.receive()
                log(x)
            }
        }
    }

    @Test
    fun testDelayInLaunch() = runTest {
        val realStartTime = System.currentTimeMillis()
        val virtualStartTime = currentTime

        bar()

        println("Real time: ${System.currentTimeMillis() - realStartTime} ms") // ~ 11 ms
        println("Virtual time: ${currentTime - virtualStartTime} ms")             // 1000 ms
    }

    suspend fun bar() = coroutineScope {
        launch { // Don't use Dispatchers.Default here
            delay(1000)    // auto-advances without delay
            println("bar") // executes eagerly when bar() is called
        }
    }

    @Test
    fun testWithTimeoutOrNull() = runTest {
        log("Start test")

        val result = withTimeoutOrNull(1300L) {
            repeat(10) { i ->
                log("I'm sleeping $i ...")
                delay(500L)
            }

            "Done" // will get cancelled before it produces this result
        }

        log("Result is $result")

        val output = when (result) {
            null -> "The coroutine was canceled"
            else -> "The coroutine was successfully completed"
        }

        log(output)
    }

    var acquired = 0

    inner class Resource {
        init { acquired++ } // Acquire the resource

        fun close() { acquired-- } // Release the resource
    }

    @Test
    fun testWithTimeout_resLeak() {
        runBlocking {
            repeat(100_000) { // Launch 10K coroutines
                launch {
                    val resource = withTimeout(300) {
                        val acquiredResource = Resource() // Acquire a resource and return it from withTimeout block
                        delay((1..10).random().toLong())
                        acquiredResource
                    }

                    resource.close() // Release the resource
                }
            }
        }

        // Outside of runBlocking all coroutines have completed
        println(acquired) // Print the number of resources still acquired
    }

    @Test
    fun testWithTimeout_resNoLeak() {
        runBlocking {
            repeat(100_000) { // Launch 10K coroutines
                launch {
                    var resource: Resource? = null

                    try {
                        withTimeout(300) {
                            resource = Resource() // Acquire a resource and return it from withTimeout block
                            delay((1..10).random().toLong())
                        }

                        resource?.close() // Release the resource
                    } catch (ex: CancellationException) {
                        resource?.close() // Release the resource - Without this line, the test may print non-zero values.
                    } finally {
//                        resource?.close() // Release the resource - This line can replace 2 identical previous lines.
                    }
                }
            }
        }

        // Outside of runBlocking all coroutines have completed
        println(acquired) // Print the number of resources still acquired
    }

    @Test
    fun testWithTimeoutOrNull_resNoLeak() {
        runBlocking {
            repeat(100_000) { // Launch 10K coroutines
                launch {
                    var resource: Resource? = null

                    withTimeoutOrNull(300) {
                        resource = Resource() // Acquire a resource
                        delay((1..10).random().toLong())
                    }

                    resource?.close() // Release the resource
                }
            }
        }

        // Outside of runBlocking all coroutines have completed
        println(acquired) // Print the number of resources still acquired
        Assert.assertEquals(0, acquired)
    }

    @Test
    fun testSafetyOfSingleCoroutine() {
        val numberOfThreads = 5
        val numberOfLoops = 100000

        runBlocking {
            launch (Executors.newFixedThreadPool(numberOfThreads).asCoroutineDispatcher()) {
                var x = 0
                val threads = mutableSetOf<Thread>()

                for (i in 0 until numberOfLoops) {
                    x++
                    threads.add(Thread.currentThread())
                    yield()
                }

                println("Result: $x")
                println("Threads: $threads")

                assertThat(x).isEqualTo(numberOfLoops)
                assertThat(threads.size).isAtMost(numberOfThreads)
            }
        }
    }

    @Test
    fun testDebugCoroutines() = runBlocking<Unit> {
        val a = async {
            println("I'm computing part of the answer")
            6
        }

        val b = async(start = CoroutineStart.LAZY) {
            println("I'm computing another part of the answer")
            7
        }

        println("The answer is ${a.await() * b.await()}")
    }

    @Test
    fun testRunTest() = runTest {
        // runTest() skips delays but preserves the execution order by using TestCoroutineScheduler
        launch {
            delay(3000)
            prn("Finished third")
        }

        launch {
            delay(1000)
            prn("Finished first")
        }

        launch(Dispatchers.Default) {
            // Dispatchers.Default knows nothing about TestCoroutineScheduler,
            // so it doesn't skip the delay
            delay(500)
            prn("Finished fourth")
        }

        launch {
            delay(2000)
            prn("Finished second")
        }
    }

    @Test
    fun testCoroutineBuilders() = runBlocking {
        // All 'this' here are CoroutineScope objects
        assertIsCoroutineScope(this)
        prn("runBlocking - start: $this")

        val runBlockingJob = coroutineContext.job

        coroutineScope {
            assertIsCoroutineScope(this)
            prn("coroutineScope: $this")
        }

        supervisorScope {
            assertIsCoroutineScope(this)
            prn("supervisorScope: $this")
        }

        withContext(coroutineContext) {
            assertIsCoroutineScope(this)
            prn("withContext: $this")

            val withContextParentJob = coroutineContext.job.parent
            assertThat(withContextParentJob).isEqualTo(runBlockingJob)

            launch {
                assertIsCoroutineScope(this)
                prn("launch in withContext: $this")
            }
        }

        launch {
            assertIsCoroutineScope(this)
            prn("launch: $this")
        }

        launch {
            assertIsCoroutineScope(this)
            prn("outer launch: $this")

            launch {
                assertIsCoroutineScope(this)
                prn("launch in launch: $this")
            }
        }

        val asyncResult = async() {
            assertIsCoroutineScope(this)
            prn("async: $this")
        }

        assertIsCoroutineScope(this)
        prn("runBlocking - finish: $this")
    }

    private fun assertIsCoroutineScope(obj: Any?) = assertThat(obj is CoroutineScope).isTrue()

    @Test
    fun testWithContextCancelation() = runTest {
        prn("Start test")
        var withContextJob: Job? = null

        launch {
            prn("Start launch 1")

            withContext(coroutineContext) {
                withContextJob = coroutineContext.job
                delay(2000)
                prn("This should not be displayed")
            }
        }

        val launchJob = launch {
            prn("Start launch 2")

            withContext(coroutineContext) {
                try {
                    delay(2000)
                    prn("This should not be displayed too")
                } catch (ex: Exception) {
                    prn("Exception: $ex")
                }
            }
        }

        delay(1000)
        prn("Continue test")
        withContextJob?.cancel("Cancel withContext job")
        launchJob.cancel()
        prn("Finish test")
    }

    @Test
    fun testCoroutineScope() = runTest {
        prn(
            coroutineScope {
                val one = async { fetchOne() }
                val two = async { fetchTwo() }
                one.await() + two.await()
            }
        )
    }

    @Test
    fun testCoroutineScopeA() = runTest {
        prn(
            coroutineScopeA {
                val one = async { fetchOne() }
                val two = async { fetchTwo() }
                one.await() + two.await()
            }
        )
    }

    private suspend fun fetchOne(): String {
        return withTimeout(1500) {
            delay(1000)
            "1"
        }
    }

    private suspend fun fetchTwo(): String {
        try {
            delay(1000)
            return "2"
        } catch (ex: Exception) {
            prn("Failed with exception: $ex")
            return ""
        }
    }

    /** Alternative implementation of the coroutineScope() function */
    private suspend fun <T> coroutineScopeA(block: suspend CoroutineScope.() -> T): T =
        withContext(EmptyCoroutineContext, block)

    @Test
    fun testEmptyScopeJob() = runTest {
        launchInScope(EmptyCoroutineContext)
    }

    @Test
    fun testScopeJob() = runTest {
        launchInScope(Job())
    }

    @Test
    fun testScopeJobWithParent() = runTest {
        launchInScope(Job(coroutineContext.job)) // The test will wait for this child job to complete
    }

    private suspend fun launchInScope(context: CoroutineContext) {
        val scope = CoroutineScope(context)

        scope.launch {
            sleep(1000)
            println("Done")
        }.join()

        // This is necessary to successfully complete the test if the scope job has a parent job
        (context[Job] as? CompletableJob)?.run { complete() }
    }

    /**
     * Checks the coroutineContext of the CoroutineScope.
     *
     * Usage: scopeCheck(this)
     */
    suspend fun scopeCheck(scope: CoroutineScope) {
        println(scope.coroutineContext === coroutineContext)
    }

    @Test
    fun testStartCoroutinesFromSuspendFunction() = runBlocking {
        prn("Start")
        startCoroutinesFromSuspend()
        prn("Finish")
        sleep(1000)
    }

    @Test
    fun testStartCoroutinesFromSuspendFunction_2() = runBlocking {
        prn("Start")

        coroutineScope {
            startCoroutinesFromSuspend()
        }

        prn("Finish")
        sleep(1000)
    }

    private suspend fun startCoroutinesFromSuspend() {
        // We can start coroutines inside a suspend function using launch() and async().
        CoroutineScope(Dispatchers.Default).launch {
            sleep(700)
            prn("Launch in custom scope")
        }

        // If launch() and async() run inside coroutineScope() or withContext(),
        // then the suspend function waits for them to complete.
        coroutineScope {
            launch {
                sleep(200)
                prn("Launch in coroutineScope")
            }
        }

        withContext(NonCancellable) {
            async {
                sleep(100)
                prn("Async in withContext")
            }
        }

        // It makes sense in a custom CoroutineScope to use a Job with the current Job as the parent.
        // Then running this suspend function (startCoroutinesFromSuspend()) inside the coroutineScope
        // will cause it to wait for completion of the custom CoroutineScope.
        val scopeJob = Job(coroutineContext.job)
        CoroutineScope(Dispatchers.Default + scopeJob).launch {
            sleep(100)
            prn("Launch in custom scope with parent job")
            scopeJob.complete()
        }
    }

    //endregion

    //region Cancelation

    @Test
    fun testCancelCoroutine() = runTest {
        withContext(Dispatchers.Default) {
            // Used as a signal that the coroutine has started running
            val job1Started = CompletableDeferred<Unit>()

            val job1: Job = launch {
                println("The coroutine has started")

                // Completes the CompletableDeferred,
                // signaling that the coroutine has started running
                job1Started.complete(Unit)

                try {
                    // Suspends indefinitely
                    // Without cancellation, this call would never return
                    delay(Duration.INFINITE)
                } catch (e: CancellationException) {
                    println("The coroutine was canceled: $e")

                    // Always rethrow cancellation exceptions!
                    throw e
                }

                println("This line will never be executed")
            }

            // Waits for job1 to start before canceling it
            job1Started.await()

            // Cancels the coroutine, so delay() throws a CancellationException
            job1.cancel()

            // async returns a Deferred handle, which inherits from Job
            val job2 = async {
                // If the coroutine is canceled before its body starts executing,
                // this line may not be printed
                println("The second coroutine has started")

                try {
                    // Equivalent to delay(Duration.INFINITE)
                    // Suspends until this coroutine is canceled
                    awaitCancellation()

                } catch (e: CancellationException) {
                    println("The second coroutine was canceled")
                    throw e
                }
            }
            job2.cancel()
        }
        // Coroutine builders such as withContext() or coroutineScope()
        // wait for all child coroutines to complete,
        // even when the children are canceled
        println("All coroutines have completed")
    }

    @Test
    fun testCancellationPropagation() = runTest {
        withContext(Dispatchers.Default) {
            // Used as a signal that the child coroutines have been launched
            val childrenLaunched = CompletableDeferred<Unit>()

            // Launches two child coroutines
            val parentJob = launch {
                launch {
                    println("Child coroutine 1 has started running")
                    try {
                        awaitCancellation()
                    } finally {
                        println("Child coroutine 1 has been canceled")
                    }
                }
                launch {
                    println("Child coroutine 2 has started running")
                    try {
                        awaitCancellation()
                    } finally {
                        println("Child coroutine 2 has been canceled")
                    }
                }
                // Completes the CompletableDeferred,
                // signaling that the child coroutines have been launched
                childrenLaunched.complete(Unit)
            }
            // Waits for the parent coroutine to signal that it has launched
            // all of its children
            childrenLaunched.await()

            // Cancels the parent coroutine, which cancels all its children
            parentJob.cancel()
        }
    }

    @Test
    fun testCommonSuspendingFunctions() = runTest {
        withContext(Dispatchers.Default) {
            val childJobs = listOf(
                launch {
                    // Suspends until canceled
                    awaitCancellation()
                },
                launch {
                    // Suspends until canceled
                    delay(Duration.INFINITE)
                },
                launch {
                    val channel = Channel<Int>()
                    // Suspends while waiting for a value that is never sent
                    channel.receive()
                },
                launch {
                    val deferred = CompletableDeferred<Int>()
                    // Suspends while waiting for a value that is never completed
                    deferred.await()
                    prn("This text will never be printed")
                },
                launch {
                    val mutex = Mutex(locked = true)
                    // Suspends while waiting for a mutex that remains locked indefinitely
                    mutex.lock()
                }
            )

            // Gives the child coroutines time to start and suspend
            delay(100.milliseconds)

            // Cancels all child coroutines
            childJobs.forEach { it.cancel() }
        }
        println("All child jobs completed!")
    }

    @Test
    fun testIsActive() = runTest {
        withContext(Dispatchers.Default) {
            val unsortedList = MutableList(10) { Random.nextInt() }

            // Starts a long-running computation
            val listSortingJob = launch {
                var i = 0

                // Repeatedly sorts the list while the coroutine remains active
                while (isActive) {
                    unsortedList.sort()
                    ++i
                }

                println("Stopped sorting the list after $i iterations")
            }

            // Sorts the list for 100 milliseconds, then considers it sorted enough
            delay(100.milliseconds)

            // Cancels the sorting when the result is good enough
            listSortingJob.cancel()

            // Waits until the sorting coroutine finishes
            // before accessing the shared list to avoid data races
            listSortingJob.join()

            // You can use the cancelAndJoin() function to cancel a coroutine and
            // wait for it to finish in a single call.

            println("The list is probably sorted: $unsortedList")
        }
    }

    @Test
    fun testEnsureActive() = runTest {
        withContext(Dispatchers.Default) {
            val childJob = launch {
                var start = 0

                try {
                    while (true) {
                        ++start
                        // Checks the Collatz conjecture for the current number
                        var n = start

                        while (n != 1) {
                            // Throws CancellationException if the coroutine is canceled
                            ensureActive()
                            n = if (n % 2 == 0) n / 2 else 3 * n + 1
                        }
                    }
                } finally {
                    println("Checked the Collatz conjecture for 0..${start-1}")
                }
            }

            // Runs the computation for one second
            delay(100.milliseconds)

            // Cancels the coroutine
            childJob.cancel()
        }
    }

    @Test
    fun testYield() = runTest {
        runBlocking {
            val coroutineCount = 5
            repeat(coroutineCount) { coroutineIndex ->
                launch {
                    val id = coroutineIndex + 1
                    repeat(5) { iterationIndex ->
                        val iteration = iterationIndex + 1
                        // Temporarily suspends to give other coroutines a chance to run
                        // Without this, the coroutines run sequentially
                        yield()
                        // Prints the coroutine index and iteration index
                        println("$id * $iteration = ${id * iteration}")
                    }
                }
            }
        }
    }

    @Test
    fun testRunInterruptible() = runTest {
        withContext(Dispatchers.Default) {
            val childStarted = CompletableDeferred<Unit>()

            val childJob = launch {
                try {
                    // Cancellation triggers a thread interruption
                    runInterruptible {
                        childStarted.complete(Unit)

                        try {
                            // Blocks the current thread for a very long time
                            Thread.sleep(Long.MAX_VALUE)
                        } catch (e: InterruptedException) {
                            println("Thread interrupted (Java): $e")
                            throw e
                        }
                    }
                } catch (e: CancellationException) {
                    println("Coroutine canceled (Kotlin): $e")
                    throw e
                }
            }

            childStarted.await()

            // Cancels the coroutine and interrupts the thread
            // by running Thread.sleep()
            childJob.cancel()
        }
    }

    private class MyService {
        val serviceStarted = CompletableDeferred<Unit>()

        fun startService() {
            println("Starting the service...")
            serviceStarted.complete(Unit)
        }

        suspend fun shutdownServiceAndWait() {
            println("Shutting down...")
            delay(100.milliseconds)
            println("Successfully shut down!")
        }
    }

    @Test
    fun testNonCancellable() = runTest {
        withContext(Dispatchers.Default) {
            with(MyService()) {
                val childJob = launch {
                    startService()

                    try {
                        awaitCancellation()
                    } finally {
                        withContext(NonCancellable) {
                            // Without withContext(NonCancellable),
                            // This function doesn't complete because the coroutine is canceled
                            shutdownServiceAndWait()
                        }
                    }
                }

                serviceStarted.await()
                childJob.cancel()
            }
        }

        println("Exiting the program")
    }

    private suspend fun slowOperation(): Int {
        try {
            delay(300.milliseconds)
            return 5
        } catch (e: CancellationException) {
            println("The slow operation has been canceled: $e")
            throw e
        }
    }

    private suspend fun fastOperation(): Int {
        try {
            delay(15.milliseconds)
            return 14
        } catch (e: CancellationException) {
            println("The fast operation has been canceled: $e")
            throw e
        }
    }

    @Test
    fun testTimeout() = runTest {
        withContext(Dispatchers.Default) {
            val slow = withTimeoutOrNull(100.milliseconds) {
                slowOperation()
            }

            println("The slow operation finished with $slow")

            val fast = withTimeoutOrNull(100.milliseconds) {
                fastOperation()
            }

            println("The fast operation finished with $fast")
        }
    }

    //endregion

    //region Suspending a coroutine

    @Test
    fun testCallbackInsideSuspend() = runTest {
        prn("Start test")
        prn(doWorkByCompletableDeferred(true))
        prn("Finish test")
    }

    @Test
    fun testCallbackInsideSuspend_Cancel() = runTest {
        prn("Start test")

        launch {
            prn(doWorkByCompletableDeferred(true))
        }.apply {
            delay(100)
            prn("Cancel job")
            cancel()
        }

        prn("Finish test")

        // Wait longer than the doWork() function executes to ensure that it has not completed
        // (there is no "Finish work" text in the log).
        Thread.sleep(2000)
    }

    @Test
    fun testCallbackInsideSuspend_Error() = runTest {
        prn("Start test")

        try {
            prn(doWorkByCompletableDeferred(false))
        } catch (e: Exception) {
            prn("The work was not completed due to: ${e.message}")
        }

        prn("Finish test")
    }

    @Test
    fun testSuspendCoroutine() = runTest {
        prn("Start test")
        prn(doWorkBySuspendCoroutine(true))
        prn("Finish test")
    }

    @Test
    fun testSuspendCoroutine_Cancel() = runTest {
        prn("Start test")

        launch {
            prn(doWorkBySuspendCoroutine(true))
        }.apply {
            delay(100)
            prn("Cancel job")
            cancel()
        }

        prn("Finish test")

        // Wait longer than the doWork() function executes to ensure that it has not completed
        // (there is no "Finish work" text in the log).
        Thread.sleep(2000)
    }

    @Test
    fun testSuspendCoroutine_Error() = runTest {
        prn("Start test")

        try {
            prn(doWorkBySuspendCoroutine(false))
        } catch (e: Exception) {
            prn("The work was not completed due to: ${e.message}")
        }

        prn("Finish test")
    }

    private suspend fun doWorkByCompletableDeferred(success: Boolean = true): String {
        // Gemini agreed that, for simple use of callbacks inside coroutines, this approach is a
        // good alternative to using suspendCancellableCoroutine() (see doWorkBySuspendCoroutine()).
        val supervisorJob = SupervisorJob(coroutineContext[Job])
        val workCompleted = CompletableDeferred<String>(supervisorJob)
        val user = "John"

        val callback = object : WorkCallback {
            override fun onComplete(result: String) {
                workCompleted.complete(result)
            }

            override fun onFail(e: Exception) {
                workCompleted.completeExceptionally(e)
            }
        }

        val workThread = doWork(user, callback, success)
        prn("$user is working")
        supervisorJob.invokeOnCompletion { workThread.interrupt() }

        return try {
            workCompleted.await()
        } catch (e: CancellationException) {
            prn("$user could not complete the work due to: ${e.message}")
            throw e
        } finally {
            prn("workCompleted.isCancelled = ${workCompleted.isCancelled}")
            supervisorJob.cancel()
        }
    }

    private suspend fun doWorkBySuspendCoroutine(success: Boolean = true) = suspendCancellableCoroutine { continuation ->
        val user = "Jessie"

        val callback = object : WorkCallback {
            override fun onComplete(result: String) {
                continuation.resume(result)
            }

            override fun onFail(e: Exception) {
                continuation.resumeWithException(e)
            }
        }

        val workThread = doWork(user, callback, success)
        prn("$user is working")

        continuation.invokeOnCancellation {
            workThread.interrupt()
            prn("$user could not complete the work due to: ${it?.message}")
        }
        // At this point the coroutine is suspended by suspendCancellableCoroutine until callback fires
    }

    private fun doWork(user: String, callback: WorkCallback, success: Boolean = true) = thread {
        val timeoutMillis: Long = if (success) 1000 else 200
        prn("Start work")
        Thread.sleep(timeoutMillis) // Long-term work simulation
        prn("Finish work")

        if (success) callback.onComplete("$user completed the work")
        else callback.onFail(RuntimeException("Unexpected error"))
    }

    interface WorkCallback {
        fun onComplete(result: String = "Completed")
        fun onFail(e: Exception)
    }

    //endregion

    //region Composing suspending functions

    @Test
    fun testDelay() = runBlocking {
        printTimeWithMessage("Start")
        delay(1000)
        printTimeWithMessage("Finish")
    }

    @Test
    fun testDelayWithLaunch() = runBlocking {
        launch {
            printTimeWithMessage("Start in launch")
            delay(1000)
            printTimeWithMessage("Finish in launch")
        }

        printTimeWithMessage("After launch")
    }

    suspend fun doSomethingUsefulOne(): Int {
        prnt("doSomethingUsefulOne()")
        delay(1000L)
        return 13
    }

    suspend fun doSomethingUsefulTwo(): Int {
        prnt("doSomethingUsefulTwo()")
        delay(1000L)
        return 29
    }

    @Test
    fun testSuspendFunctionsSequential() = runBlocking  {
        val time = measureTimeMillis {
            val one = doSomethingUsefulOne()
            val two = doSomethingUsefulTwo()
            println("The answer is ${one + two}")
        }

        println("Completed in $time ms")
    }

    @Test
    fun testSuspendFunctionsConcurrent() = runBlocking  {
        val time = measureTimeMillis {
            val one = async { doSomethingUsefulOne() }
            val two = async { doSomethingUsefulTwo() }

            prn("The answer is ${one.await() + two.await()}")
        }

        prn("Completed in $time ms")
    }

    @Test
    fun testSuspendFunctionsConcurrentWithLaunch() = runBlocking  {
        /// As fast as testSuspendFunctionsConcurrent(), but more verbose
        var one: Int? = null
        var two: Int? = null

        val time = measureTimeMillis {
            val l1 = launch { one = doSomethingUsefulOne() }
            val l2 = launch { two = doSomethingUsefulTwo() }

            l1.join()
            l2.join()
            println("The answer is ${one!! + two!!}")
        }

        println("Completed in $time ms")
    }

    @Test
    fun testSuspendFunctionsLazy() = runBlocking  {
        val time = measureTimeMillis {
            val one = async(start = CoroutineStart.LAZY) { doSomethingUsefulOne() }
            val two = async(start = CoroutineStart.LAZY) { doSomethingUsefulTwo() }

            // some CONCURRENT computation
            one.start() // start the first one
            two.start() // start the second one

            println("The answer is ${one.await() + two.await()}")
        }

        println("Completed in $time ms")
    }

    @Test
    fun testConcurrentSum() = runBlocking {
        val time = measureTimeMillis {
            println("The answer is ${concurrentSum()}")
        }

        println("Completed in $time ms")
    }

    private suspend fun concurrentSum(): Int = coroutineScope {
        val one = async { doSomethingUsefulOne() }
        val two = async { doSomethingUsefulTwo() }
        one.await() + two.await()
    }

    @Test
    fun testFailedConcurrentSum() = runBlocking<Unit> {
        try {
            failedConcurrentSum()
        } catch(e: ArithmeticException) {
            println("Computation failed with ArithmeticException")
        }
    }

    private suspend fun failedConcurrentSum(): Int = coroutineScope {
        val one = async<Int> {
            try {
                delay(Long.MAX_VALUE) // Emulates very long computation
                42
            } catch (ex: CancellationException) {
                println("First child was cancelled")
                throw ex
            }
        }

        val two = async<Int> {
            println("Second child throws an exception")
            throw ArithmeticException()
        }

        one.await() + two.await()
    }

    //endregion

    //region Coroutine context and dispatchers

    @Test
    fun testDispatchersThreads() = runTest {
        launch { // context of the parent, runTest coroutine
            println("runTest dispatcher    : ${getWorkingInThreadMessage()}")
        }

        launch(Dispatchers.Unconfined) { // not confined -- will work with runTest thread
            println("Unconfined            : ${getWorkingInThreadMessage()}")
        }

        launch(Dispatchers.Default) { // will get dispatched to DefaultDispatcher
            println("Default               : ${getWorkingInThreadMessage()}")
        }

        launch(newSingleThreadContext("MyOwnThread")) { // will get its own new thread
            println("newSingleThreadContext: ${getWorkingInThreadMessage()}")
        }
    }

    private fun getWorkingInThreadMessage(prefix: String = "I'm working") =
        "$prefix in thread [${Thread.currentThread().name}]"

    @Test
    fun testDispatchersThreadsAfterSuspension() = runTest {
        launch(Dispatchers.Unconfined) {
            // not confined -- starts work with [Test worker] thread
            println("Unconfined        : ${getWorkingInThreadMessage()}")
            delay(500)
            // resumes work with [kotlinx.coroutines.DefaultExecutor] thread that delay() function is using
            println("Unconfined        : ${getWorkingInThreadMessage("After delay")}")
        }

        launch {
            // context of the parent - starts work with [Test worker] thread
            println("runTest dispatcher: ${getWorkingInThreadMessage()}")
            delay(1000)
            // continues work with [Test worker] thread
            println("runTest dispatcher: ${getWorkingInThreadMessage("After delay")}")
        }
    }

    @Test
    fun testJumpingBetweenThreads() {
        newSingleThreadContext("Ctx1").use { ctx1 ->
            newSingleThreadContext("Ctx2").use { ctx2 ->
                runBlocking(ctx1) {
                    log("Started in ctx1")

                    withContext(ctx2) {
                        log("Working in ctx2")
                    }

                    log("Back to ctx1")
                }
            }
        }
    }

    @Test
    fun testJumpingBetweenThreads_2() {
        newSingleThreadContext("Ctx1").use { ctx1 ->
            newSingleThreadContext("Ctx2").use { ctx2 ->
                runBlocking(ctx1) {
                    log("Started in ctx1")

                    withContext(ctx2) {
                        log("Working in ctx2")
                        delay(100)
                        log("withContext(ctx2) is completed")
                    }

                    launch(ctx2) { /// This isn't full analog for withContext(), because it starts a new coroutine
                        log("Launch in ctx2")
                        delay(100)
                        log("launch(ctx2) is completed")
                    }.join()

                    withContext(GlobalScope.coroutineContext) {
                        log("Working in GlobalScope coroutineContext")
                        log("withContext(GlobalScope.coroutineContext) job is ${coroutineContext[Job]}")
                        delay(100)
                        log("withContext(GlobalScope.coroutineContext) is completed")
                    }

                    GlobalScope.launch() {
                        log("Working in GlobalScope")
                        log("GlobalScope.launch() job is ${coroutineContext[Job]}")
                        delay(1000)
                        log("GlobalScope.launch() is completed")
                    }

                    GlobalScope.launch(coroutineContext) {
                        log("Don't working in GlobalScope")
                        log("GlobalScope.launch(coroutineContext) job is ${coroutineContext[Job]}")
                        delay(100)
                        log("GlobalScope.launch(coroutineContext) is completed")
                    }

                    log("Back to ctx1")
                    log("My job is ${coroutineContext[Job]}")
                }
            }
        }
    }

    @Test
    fun testChildrenOfCoroutine() = runBlocking {
        // launch a coroutine to process some kind of incoming request
        val request = launch {
            // it spawns two other jobs
            launch(Job()) {
                println("job1: I run in my own Job and execute independently!")
                delay(1000)
                println("job1: I am not affected by cancellation of the request")
            }

            // and the other inherits the parent context
            launch {
                delay(100)
                println("job2: I am a child of the request coroutine")
                delay(1000)
                println("job2: I will not execute this line if my parent request is cancelled")
            }
        }

        delay(500)
        request.cancel() // cancel processing of the request
        println("main: Who has survived request cancellation?")
        delay(2000) // delay the main thread for a second to see what happens
    }

    @Test
    fun testParentalResponsibilities() = runBlocking {
        val request = launch {
            repeat(3) { i -> // launch a few children jobs
                launch  {
                    delay((i + 1) * 200L) // variable delay 200ms, 400ms, 600ms
                    println("Coroutine $i is done")
                }
            }
            println("request: I'm done and I don't explicitly join my children that are still active")
        }

        val time = measureTimeMillis {
            request.join() // wait for completion of the request, including all its children
        }

        println("Now processing of the request is completed in $time ms")
    }

    @Test
    fun testNamingCoroutines() = runBlocking(CoroutineName("main")) {
        log("Started main coroutine")

        // run two background value computations
        val v1 = async(CoroutineName("v1coroutine")) {
            delay(500)
            log("Computing v1")

            withContext(Dispatchers.Default + CoroutineName("v1coroutine-default")) {
                log("Computing v1 is finished")
                6
            }
        }

        val v2 = async(CoroutineName("v2coroutine")) {
            delay(1000)
            log("Computing v2")
            7
        }

        log("The answer for v1 * v2 = ${v1.await() * v2.await()}")
    }

    @Test
    fun testThreadLocalData() = runBlocking {
        val threadLocal = ThreadLocal<String>()
        threadLocal.set("main")
        println("Pre-main, current thread: ${Thread.currentThread()}, thread local value: '${threadLocal.get()}'")
        assertThat(threadLocal.get()).isEqualTo("main")

        val job = launch(Dispatchers.Default + threadLocal.asContextElement(value = "launch")) {
            println("Launch start, current thread: ${Thread.currentThread()}, thread local value: '${threadLocal.get()}'")
            assertThat(threadLocal.get()).isEqualTo("launch")
//            yield()
            withContext(Dispatchers.IO) {
                println("After yield, current thread: ${Thread.currentThread()}, thread local value: '${threadLocal.get()}'")
                assertThat(threadLocal.get()).isEqualTo("launch")
            }
        }

        job.join()

        launch() {
            println("Launch without dispatcher & threadLocal, current thread: ${Thread.currentThread()}, thread local value: '${threadLocal.get()}'")
            assertThat(threadLocal.get()).isEqualTo("main")
        }.join()

        launch(Dispatchers.Default) {
            println("Launch with new dispatcher but without threadLocal, current thread: ${Thread.currentThread()}, thread local value: '${threadLocal.get()}'")
            assertThat(threadLocal.get()).isNull()
        }.join()

        println("Post-main, current thread: ${Thread.currentThread()}, thread local value: '${threadLocal.get()}'")
        assertThat(threadLocal.get()).isEqualTo("main")

        withContext(Dispatchers.IO) {
            println("Old coroutine#1 with new dispatcher, current thread: ${Thread.currentThread()}, thread local value: '${threadLocal.get()}'")
            assertThat(threadLocal.get()).isNull()
        }

        withContext(EmptyCoroutineContext) {
            println("Old coroutine#1 with EmptyCoroutineContext, current thread: ${Thread.currentThread()}, thread local value: '${threadLocal.get()}'")
            assertThat(threadLocal.get()).isEqualTo("main")
        }

        withContext(threadLocal.asContextElement(value = "main2")) {
            println("Old coroutine#1 with new threadLocal, current thread: ${Thread.currentThread()}, thread local value: '${threadLocal.get()}'")
            assertThat(threadLocal.get()).isEqualTo("main2")
        }

        println("Finish-main, current thread: ${Thread.currentThread()}, thread local value: '${threadLocal.get()}'")
        assertThat(threadLocal.get()).isEqualTo("main")

        threadLocal.set("main_new")
        println("Finish-main_new, current thread: ${Thread.currentThread()}, thread local value: '${threadLocal.get()}'")
        assertThat(threadLocal.get()).isEqualTo("main_new")
    }

    @Test
    fun testMutableThreadLocalData() = runBlocking {
//        val threadLocal = ThreadLocalString("main")
        val threadLocal = ThreadLocalAtomicString("main")
//        val threadLocal = ThreadLocalInteger("main".length)
//        val threadLocal = ThreadLocalAtomicInteger("main".length)

        val coroutineDispatcher = Dispatchers.Default
//        val coroutineDispatcher = newSingleThreadContext("CustomThread")

        fun logThreadLocal(prefix: String = "?") =
            prn("$prefix, threadLocal: '${threadLocal.getValue()}'")

        logThreadLocal("Pre-main")
        assertThat(threadLocal.getValue()).isEqualTo("main")

        launch(coroutineDispatcher + threadLocal.asContextElement(value = "launch")) {
            logThreadLocal("Launch start")
            assertThat(threadLocal.getValue()).isEqualTo("launch")

            withContext(Dispatchers.IO) {
                logThreadLocal("withContext")
                assertThat(threadLocal.getValue()).isEqualTo("launch")

                threadLocal.setValue("withContext")
                logThreadLocal("withContext changed value")
                assertThat(threadLocal.getValue()).isEqualTo("withContext")
            }

            logThreadLocal("launch continue")
            assertThat(threadLocal.getValue()).isEqualTo("withContext") // Fails for threadLocal = ThreadLocalString() and threadLocal = ThreadLocalInteger()
        }.join()

        logThreadLocal("Post-main")
        assertThat(threadLocal.getValue()).isEqualTo("main")
    }

    interface IThreadLocal<V, P> {
        val threadLocal: ThreadLocal<P>

        fun box(value: V): P

        fun getValue(): V

        fun setValue(value: V)

        fun asContextElement(value: V = getValue()): ThreadContextElement<P> =
            threadLocal.asContextElement(box(value))
    }

    class ThreadLocalString(value: String = "") : IThreadLocal<String, String> {
        override val threadLocal: ThreadLocal<String> = object : ThreadLocal<String>() {
            override fun initialValue(): String {
                return box(value)
            }
        }

        override fun box(value: String): String = value

        override fun getValue(): String = threadLocal.get()!!

        override fun setValue(value: String) = threadLocal.set(value)
    }

    class ThreadLocalAtomicString(value: String = "") : IThreadLocal<String, AtomicString> {
        override val threadLocal: ThreadLocal<AtomicString> = object : ThreadLocal<AtomicString>() {
            override fun initialValue(): AtomicString {
                return box(value)
            }
        }

        override fun box(value: String): AtomicString = AtomicString(value)

        override fun getValue(): String = threadLocal.get()!!.get()

        override fun setValue(value: String) = threadLocal.get()!!.set(value)
    }

    class ThreadLocalInteger(value: Int = 0) : IThreadLocal<Int, Int> {
        override val threadLocal: ThreadLocal<Int> = object : ThreadLocal<Int>() {
            override fun initialValue(): Int {
                return box(value)
            }
        }

        override fun box(value: Int): Int = value

        override fun getValue(): Int = threadLocal.get()!!

        override fun setValue(value: Int) = threadLocal.set(value)
    }

    class ThreadLocalAtomicInteger(value: Int = 0) : IThreadLocal<Int, AtomicInteger> {
        override val threadLocal: ThreadLocal<AtomicInteger> = object : ThreadLocal<AtomicInteger>() {
            override fun initialValue(): AtomicInteger {
                return box(value)
            }
        }

        override fun box(value: Int): AtomicInteger = AtomicInteger(value)

        override fun getValue(): Int = threadLocal.get()!!.get()

        override fun setValue(value: Int) = threadLocal.get()!!.set(value)
    }

    @OptIn(ExperimentalStdlibApi::class)
    @Test
    fun logCurrentDispatcher() = runTest {
        val dispatcher = coroutineContext[CoroutineDispatcher]!!
        println("dispatcher = $dispatcher")
        println("currentThread = ${Thread.currentThread().name}")
    }

    //endregion

    //region Cold flows

    @Test
    fun testSequences() = runBlocking  {
        simpleSequence().forEach { value -> println(value) }
    }

    private suspend fun simpleSequence(): Sequence<Int> = sequence { // sequence builder
        for (i in 1..3) {
            Thread.sleep(100) // pretend we are computing it
//            delay(100) /// Restricted suspending functions can only invoke member or extension suspending functions on their restricted coroutine scope
            yield(i) // yield next value
        }
    }

    @Test
    fun testFlows() = runBlocking<Unit> {
        // Launch a concurrent coroutine to check if the main thread is blocked
        launch {
            for (k in 1..3) {
                printTimeWithMessage("I'm not blocked $k")
                delay(100)
            }
        }

        // Collect the flow
        simpleFlow().collect { value -> printTimeWithMessage(value.toString()) }
    }

    @Test
    fun testFlows_2() = runBlocking<Unit> {
        printTimeWithMessage("Calling simple function...")
        val flow = simpleFlow()

        printTimeWithMessage("Calling collect...")
        flow.collect { value -> printTimeWithMessage(value.toString()) }

        printTimeWithMessage("Calling collect again...")
        flow.collect { value -> printTimeWithMessage(value.toString()) }
    }

    private fun simpleFlow(): Flow<Int> = flow { // flow builder
        printTimeWithMessage("Flow started")

        for (i in 1..3) {
//            Thread.sleep(100) /// blocks the thread
            delay(100) // pretend we are doing something useful here
            emit(i) // emit next value
        }
    }

    @Test
    fun testFlowOf() = runBlocking<Unit> {
        flowOf(1, 2, 3, 4, 5).collect { value -> printTimeWithMessage(value.toString()) }
    }

    @Test
    fun testAsFlow() = runBlocking<Unit> {
        (1..5).asFlow().collect { value -> printTimeWithMessage(value.toString()) }
    }

    @Test
    fun testCustomOperator() = runTest {
        // Creates a flow, applies the custom map operator, and collects the transformed values
        flowOf(1, 2, 3).myMap { 2 * it }.collect {
            println("Collecting $it")
        }
    }

    // A simplified custom implementation of the default .map() operator
    fun <T, R> Flow<T>.myMap(transform: suspend (value: T) -> R): Flow<R> = flow {
        // Collects values from the upstream flow
        this@myMap.collect { value ->
            // Transforms each collected value and emits the result
            emit(transform(value))
        }
    }

    @Test
    fun testFlowOn() = runTest {
        withContext(Dispatchers.Default + CoroutineName("downstream")) {
            flow {
                // Emits in the coroutine context applied with .flowOn()
                println("Emitting '1' in ${getCoroutineName()}") // Emitting '1' in upstream
                emit(1)
            }
                // Changes the coroutine context of the upstream flow
                .flowOn(Dispatchers.IO + CoroutineName("upstream"))
                .map {
                    println("Mapping '$it' in ${getCoroutineName()}") // Transforming '1' in upstream
                    it
                }
                // Changes the coroutine context of the upstream flow again
                .flowOn(Dispatchers.IO + CoroutineName("midstream"))
                .collect {
                    // Collects in the caller's coroutine context
                    println("Collecting '$it' in ${getCoroutineName()}") // Collecting '1' in downstream
                }
        }
    }

    private suspend fun getCoroutineName() = currentCoroutineContext()[CoroutineName]?.name

    sealed interface LoadingState {
        sealed interface Terminal: LoadingState
        data class Percentage(val percents: Int): LoadingState
        data object Started: LoadingState
        data object Failed: Terminal
        data object Done: Terminal
    }

    private fun loadBlob(url: String) = flow {
        emit(LoadingState.Started)

        val failureChancePerStep = 0.1 // 1 - 0.99.pow(10.0) // ~~ 0.1

        repeat(10) { step ->
            if (Random.nextDouble() < failureChancePerStep)
                throw IOException("Failed to load!")

            emit(LoadingState.Percentage((step + 1) * 10))
            delay(10.milliseconds)
        }

        emit(LoadingState.Done)
    }.retry(3) { e ->
        if (e is IOException) {
            // This is an expected error
            // Waits for one second before retrying
            delay(1.seconds)
            true
        } else {
            // Stops retrying and rethrows unexpected exceptions
            false
        }
    }

    @Test
    fun testHandleFlowExceptions() = runTest {
        try {
            loadBlob("https://example.org/")
                .catch { e ->
                    when {
                        e.message?.startsWith("Failed to load") ?: false -> {
                            println("Intelligible error message: ${e.message}")
                            emit(LoadingState.Failed)
                        }

                        else -> throw e
                    }
                }
                .collect {
                    println("Got $it")
                }
        } catch(e: Exception) {
            println("Unintelligible error message: ${e.message?.uppercase()}")
        }
    }

    @Test
    fun testFlowCancellation() = runTest {
        val job = launch {
            val items = 1..10
            val count = Random.nextInt(items)
            println("Take $count items from the flow")

            items.asFlow()
                .myTake(count)
                .collect() {
                    delay(100)
                    println("Got $it")
                }
        }

        delay(550) // Has time to take only 5 items from the flow

        if (job.isActive) {
            println("Flow will be canceled EXTERNALLY")
            job.cancel()
        }
    }

    // Defines a simplified version of the default .take() operator
    private fun <T> Flow<T>.myTake(count: Int): Flow<T> = flow {
        require(count > 0)
        val cancellationException = CancellationException()
        var elementsRemaining = count

        try {
            this@myTake.collect {
                emit(it)
                --elementsRemaining

                if (elementsRemaining == 0) {
                    // Cancels the upstream flow after the requested number of values
                    println("Flow will be canceled internally")
                    throw cancellationException
                }
            }
        } catch (e: Throwable) {
            if (e === cancellationException) {
                // Handles the CancellationException used to cancel the upstream flow
                // Completes the flow after the set number of values in .myTake()
            } else {
                // Rethrows unexpected exceptions
                throw e
            }
        }
    }

    @Test
    fun testMyMergeOperator() = runTest {
        val flow1 = (0..3).asFlow().onEach { delay(20.milliseconds) }
        val flow2 = (6..9).asFlow().onEach { delay(50.milliseconds) }
        flow1.myMerge(flow2).collect { println(it) }
    }

    // Defines a simplified version of the default .merge() operator
    fun <T> Flow<T>.myMerge(other: Flow<T>): Flow<T> = channelFlow {
        // CoroutineScope and SendChannel are available as receivers here
        // Launches a coroutine that collects the receiver flow
        launch {
            // Collects the receiver flow
            this@myMerge.collect {
                send(it)
            }
        }
        launch {
            // Launches a coroutine that collects the other flow
            other.collect {
                // Calls SendChannel.send
                send(it)
            }
        }
    }

    @Test
    fun testChannelFlow() = runBlocking {
        val tenNumbers = channelFlow {
            repeat(10) {
//                launch { // Use 'launch' if you need to produce flow items concurrently
                    send(it)
                    prn("Sent $it")
//                }
            }
        }

        prn("Uses the default (64) buffer capacity")
        tenNumbers.collect {
            delay(10.milliseconds)
            prn("Processed $it")
        }

        println()

        prn("Removes the buffer so sending and processing interleave from the start")
        tenNumbers.buffer(0).collect {
            delay(10.milliseconds)
            prn("Processed $it")
        }
    }

    //endregion

    //region Hot flows

    data class Message(
        val senderId: Int,
        val time: Instant,
        val text: String,
    )

    interface Chatroom<T> {
        // Exposes a read-only SharedFlow to subscribers
        val messages: SharedFlow<T>

        // Sends a message to subscribers
        suspend fun sendMessageToEveryone(message: Message)
    }

    private fun <T> testChatroom(chatroom: Chatroom<T>) = runTest {
        val nUsers = 3

        withContext(Dispatchers.Default) {
            // Starts a message reader for each user
            val messageReaders = List(nUsers) { userId ->
                // Starts collection before messages are emitted
                launch(start = CoroutineStart.UNDISPATCHED) {
                    chatroom.messages.collect { message ->
                        println("User $userId received $message")
                    }
                }
            }

            // Sends a greeting from each user
            repeat(nUsers) { userId ->
                delay(10)
                chatroom.sendMessageToEveryone(
                    Message(userId, Instant.now(), "Hello from $userId!")
                )
            }

            // Delays to make sure people have enough time to chat
            delay(100.milliseconds)
            // Cancels readers because SharedFlow collection doesn't finish by itself
            messageReaders.forEach { it.cancel() }
        }
    }

    @Test
    fun testSharedFlow() {
        testChatroom(Chatroom1())
    }

    class Chatroom1 : Chatroom<Message> {
        companion object {
            const val MESSAGES_TO_REMEMBER = 10 // Sets the number of already emitted messages that new subscribers receive on subscription
        }

        // Stores the SharedFlow in a private backing property
        private val _messages = MutableSharedFlow<Message>(
            // Replays the set amount of last emitted messages to new subscribers
            replay = MESSAGES_TO_REMEMBER
        )

        // Exposes a read-only SharedFlow to subscribers
        override val messages: SharedFlow<Message> = _messages.asSharedFlow()

        // Emits the message to subscribers
        override suspend fun sendMessageToEveryone(message: Message) {
            _messages.emit(message)
        }
    }

    @Test
    fun testStateFlow() {
        testChatroom(Chatroom2())
    }

    class Chatroom2 : Chatroom<PersistentList<Message>> {
        // Use PersistentList instead of List to make immutable collection updates more efficient

        // Stores the full message history
        private val _messages = MutableStateFlow<PersistentList<Message>>(persistentListOf())

        // Exposes a read-only StateFlow with the current message history
        override val messages: StateFlow<PersistentList<Message>> = _messages.asStateFlow()

        // Sends a message to all subscribers of the messageHistory flow
        override suspend fun sendMessageToEveryone(message: Message) {
            // Adds the new message to the current history atomically
            _messages.update {
                it.add(message)
            }
        }
    }

    @Test
    fun testShareIn() = runTest {
        val nUsers = 3
        val chatroom = Chatroom1()

        withContext(Dispatchers.Default) {
            // Creates a child scope of the currently running coroutine
            val derivedFlowsScope = createDerivedCoroutineScope()

            // Creates a cold flow that will emit unique Message objects for different subscribers
            val coldFlow: Flow<Message> = chatroom.messages.map { it.copy() }

            // Shares messages between different subscribers
            val hotFlow: SharedFlow<Message> = coldFlow
                .shareIn(
                    // Starts the sharing coroutine in this scope.
                    // The upstream flow, including .map(), runs in that coroutine
                    derivedFlowsScope,

                    // Starts collecting the upstream flow immediately,
                    // before the first subscriber appears
                    SharingStarted.Eagerly,

                    // Doesn't replay previous serialized messages to new subscribers
                    replay = 0
                )

            val hotMessagesSet: MutableSet<String> = ConcurrentHashMap.newKeySet()

            // Starts a message reader for each user
            println("HOT flow:")
            val messageReaders = List(nUsers) { userId ->
                launch(start = CoroutineStart.UNDISPATCHED) {
                    hotFlow.collect { message ->
                        val messageObjectId = getObjectId(message)
                        println("User $userId observes the message: $messageObjectId")
                        hotMessagesSet.add(messageObjectId)
                    }
                }
            }

            // Sends a greeting from each user
            repeat(nUsers) { userId ->
                chatroom.sendMessageToEveryone(
                    Message(
                        userId,
                        Instant.now(),
                        "Hello from $userId!"
                    )
                )
            }

            // Delays to make sure users have enough time to receive updates
            delay(1000.milliseconds)
            println("Number of unique received messages from HOT flow: ${hotMessagesSet.size}")

            val coldMessagesSet: MutableSet<String> = ConcurrentHashMap.newKeySet()

            // Collects messages from cold flow for each user
            println("\nCOLD flow:")
            repeat(nUsers) { userId ->
                coldFlow.take(nUsers).collect { message ->
                    val messageObjectId = getObjectId(message)
                    println("User $userId got the message: $messageObjectId")
                    coldMessagesSet.add(messageObjectId)
                }
            }

            println("Number of unique received messages from COLD flow: ${coldMessagesSet.size}")

            // Cancels readers because SharedFlow collection doesn't finish by itself
            messageReaders.forEach { it.cancel() }
            // Cancels the scope that runs the derived hot flow
            derivedFlowsScope.cancel()
        }
    }

    private suspend fun createDerivedCoroutineScope() = CoroutineScope(
        currentCoroutineContext() + Job(currentCoroutineContext()[Job])
    )

    private fun getObjectId(obj: Any) =
        "${obj::class.simpleName}@${Integer.toHexString(System.identityHashCode(obj))}"

    // Flows of letters

    class Letter(val text: String) {
        override fun toString(): String {
            return "$text : ${super.toString()}"
        }
    }

    @Test
    fun testFlowsOfLetters() = runTest {
        val emitCount = 3
        val collectCount = 2

        val coldFlow = flow {
            repeat(emitCount) {
                emit(Letter("Letter ${it + 1}"))
            }
        }

        val coldLetters: MutableSet<Letter> = ConcurrentHashMap.newKeySet()

        println("COLD flow:")
        repeat(collectCount) {
            coldFlow.collect {
                println(it)
                coldLetters.add(it)
            }
        }

        println("Number of unique received letters from COLD flow: ${coldLetters.size}")
        assertThat(coldLetters.size).isEqualTo(emitCount * collectCount)

        val hotFlowScope = createDerivedCoroutineScope()
        val hotFlow = coldFlow.shareIn(hotFlowScope, SharingStarted.Lazily)
        val hotLetters: MutableSet<Letter> = ConcurrentHashMap.newKeySet()

        println("\nHOT flow:")
        val collectors = List(collectCount) {
            launch {
                hotFlow.collect {
                    println(it)
                    hotLetters.add(it)
                }
            }
        }

        delay(100.milliseconds)
        collectors.forEach { it.cancel() }
        hotFlowScope.cancel()

        println("Number of unique received letters from HOT flow: ${hotLetters.size}")
        assertThat(hotLetters.size).isEqualTo(emitCount)
    }

    @Test
    fun testHotFlowsCancellation() = runTest {
        val chatroom = Chatroom2()

        withContext(Dispatchers.Default) {
            // Creates a child scope of the currently running coroutine
            val derivedFlowsScope = createDerivedCoroutineScope()

            val totalMessages = chatroom.messages
                .map { currentMessages ->
                    currentMessages.size
                }.onEach {
                    println("There are currently $it messages")
                }.stateIn(
                    // Starts the sharing coroutine in this scope
                    derivedFlowsScope
                )

            // Updates messages
            chatroom.sendMessageToEveryone(
                Message(0, Instant.now(), "We are shutting down soon!")
            )

            delay(100.milliseconds)
            // Cancels the scope that runs the derived hot flow
            derivedFlowsScope.cancel()

            // Updates messages, but totalMessages no longer receives the update
            chatroom.sendMessageToEveryone(
                Message(0, Instant.now(), "We have shut down.")
            )

            println("Last collected messages size: ${totalMessages.value}")
            println("Actual messages size: ${chatroom.messages.value.size}")
        }
    }

    @Test
    fun testHandleHotFlowExceptions() = runTest {
        try {
            coroutineScope {
                launch {
//            launch(Job() + coroutineExceptionHandler) { // CoroutineExceptionHandler only works for root coroutines (i.e., those whose Job has no parent or whose immediate parent is the root of the scope).
                    var currentAttempt = 0

                    val stateFlow = flow {
                        delay(10.milliseconds)

                        if (currentAttempt++ < 5) {
                            println("An error happened!")
                            error("An upstream failure")
                        } else {
                            println("Success.")
                            emit(10)
                        }
                    }
                        // Restarts the upstream flow after recoverable failures
                        .retry(retries = 4) // set retries >= 5 to avoid an upstream failure
                        .stateIn(
                            // Starts the sharing coroutine in this scope
                            this@launch
                        )

                    stateFlow.collect {
                        println("Observed $it")

                        // Cancels collection and the sharing coroutine
                        this@launch.cancel()
                    }
                }
            }
        } catch (ex: CancellationException) {
            throw ex
        } catch (ex: IllegalStateException) {
            println("CATCH: ${ex.message}")
        } finally {
            println("Finish")
        }
    }

    //endregion

    //region Flow operators

    //region Transforming operators

    @Test
    fun testTransform() = runTest {
        withContext(Dispatchers.Default) {
            // Uses the default .transform() operator
            val flow = (0..4).asFlow().transform { value ->
                // Emits each value as many times as its value
                repeat(value) {
                    emit(value)
                }
            }
            println(flow.toList())
            // [1, 2, 2, 3, 3, 3, 4, 4, 4, 4]
        }
    }

    @Test
    fun testMyTransform() = runTest {
        withContext(Dispatchers.Default) {
            // Uses the custom .myTransform() operator
            val flow = (0..4).asFlow().myTransform { value ->
                // Emits each value as many times as its value
                repeat(value) {
                    emit(value)
                }
            }
            println(flow.toList())
            // [1, 2, 2, 3, 3, 3, 4, 4, 4, 4]
        }
    }

    // A simplified custom implementation of the default .transform() operator
    inline fun <T, R> Flow<T>.myTransform(
        // Accepts a suspending lambda that can emit values downstream
        crossinline transform: suspend FlowCollector<R>.(value: T) -> Unit
    ): Flow<R> = flow {
        // Collects values from the upstream flow
        this@myTransform.collect { value ->
            // Applies the transformation and emits values to the downstream flow
            this@flow.transform(value)
        }
    }

    @Test
    fun testMapNotNull() = runTest {
        withContext(Dispatchers.Default) {
            // Converts each string to Double and skips values that can't be converted
            val flow = flowOf("1.2", "10", "11", "error", "0.000")
                .mapNotNull { it.toDoubleOrNull() }

            println(flow.toList())
            // [1.2, 10.0, 11.0, 0.0]
        }
    }

    @Test
    fun testMyMapNotNull() = runTest {
        withContext(Dispatchers.Default) {
            // Converts each string to Double and skips values that can't be converted
            val flow = flowOf("1.2", "10", "11", "error", "0.000")
                .myMapNotNull { it.toDoubleOrNull() }

            println(flow.toList())
            // [1.2, 10.0, 11.0, 0.0]
        }
    }

    // A simplified custom implementation of the default .mapNotNull() operator
    inline fun <T, R> Flow<T>.myMapNotNull(
        crossinline transform: suspend (value: T) -> R
    ): Flow<R> = this@myMapNotNull.map { transform(it) }.filter { it != null }

    //endregion

    //region Filtering and size-limiting operators

    @Test
    fun testDistinctUntilChanged() = runTest {
        withContext(Dispatchers.Default) {
            // Removes repeated consecutive values from the upstream flow
            val flow = flowOf(1, 2, 3, 3, 3, 4, 5, 5, 1).distinctUntilChanged()
            println(flow.toList())
            // [1, 2, 3, 4, 5, 1]
        }
    }

    @Test
    fun testMyDistinctUntilChanged() = runTest {
        withContext(Dispatchers.Default) {
            // Removes repeated consecutive values from the upstream flow
            val flow = flowOf(1, 2, 3, 3, 3, 4, 5, 5, 1).myDistinctUntilChanged()
            println(flow.toList())
            // [1, 2, 3, 4, 5, 1]
        }
    }

    // A simplified custom version of the default .distinctUntilChanged() operator
    fun <T> Flow<T>.myDistinctUntilChanged(): Flow<T> = flow {
        var lastEmitted: Any? = Any() // A value that's equal only to itself
        this@myDistinctUntilChanged.collect { value ->
            if (lastEmitted != value) {
                this@flow.emit(value)
                lastEmitted = value
            }
        }
    }

    //endregion

    //region Concurrent processing operators

    @Test
    fun testTwentyIntsFlow() = runBlocking {
        twentyIntsFlow()
            .collect { processFlowValue(it) }
    }

    @Test
    fun testBuffer() = runBlocking {
        twentyIntsFlow()
            // Stores up to four values before applying the overflow behavior
            // Drops the oldest buffered value when the buffer is full
            .buffer(4, onBufferOverflow = BufferOverflow.DROP_OLDEST)
            .collect { processFlowValue(it) }
    }

    @Test
    fun testMyBuffer() = runBlocking {
        twentyIntsFlow()
            .myBuffer(4, onBufferOverflow = BufferOverflow.DROP_OLDEST)
            .collect { processFlowValue(it) }
    }

    @Test
    fun testBufferWithConcurrency() = runBlocking {
        twentyIntsFlow()
            // Emits the flow values in another thread to avoid blocking the collector
            .flowOn(Dispatchers.Default)
            .buffer(4, onBufferOverflow = BufferOverflow.DROP_OLDEST)
            .collect { processFlowValue(it) }
    }

    @Test
    fun testMyBufferWithConcurrency() = runBlocking {
        twentyIntsFlow()
            .flowOn(Dispatchers.Default)
            .myBuffer(4, onBufferOverflow = BufferOverflow.DROP_OLDEST)
            .collect { processFlowValue(it) }
    }

    private fun twentyIntsFlow() = flow {
        repeat(20) {
            prn("Emitting $it!")
            emit(it)
//            delay(10)
            Thread.sleep(10) // blocks the thread
        }
    }

    private suspend fun processFlowValue(value: Int) {
        prn("Processing $value!")
        delay(100.milliseconds)
    }

    fun <T> Flow<T>.myBuffer(
        capacity: Int = BUFFERED,
        onBufferOverflow: BufferOverflow = BufferOverflow.SUSPEND
    ): Flow<T> = flow {
        coroutineScope { // limit the scope of concurrent producer coroutine
            val channel = Channel<T>(capacity, onBufferOverflow)

            launch {
                collect { channel.send(it) } // send all to channel
                channel.close()
            }

            // emit all received values
            channel.consumeEach { emit(it) }
        }
    }

    fun <T> Flow<T>.myBuffer2(
        capacity: Int = BUFFERED,
        onBufferOverflow: BufferOverflow = BufferOverflow.SUSPEND
    ): Flow<T> = flow {
        coroutineScope { // limit the scope of concurrent producer coroutine
            val channel =
                produceWithOverflow(capacity = capacity, onBufferOverflow = onBufferOverflow) {
                    collect { send(it) } // send all to channel
                }

            // emit all received values
            channel.consumeEach { emit(it) }
        }
    }

    // This solution was proposed by Gemini
    fun <T> CoroutineScope.produceWithOverflow(
        capacity: Int = 0,
        onBufferOverflow: BufferOverflow = BufferOverflow.SUSPEND,
        block: suspend ProducerScope<T>.() -> Unit
    ): ReceiveChannel<T> {
        val channel = Channel<T>(capacity = capacity, onBufferOverflow = onBufferOverflow)

        // Launch a coroutine that fills the channel, binding the channel lifecycle to the lifecycle of this coroutine
        launch(coroutineContext) {
            val producerScope =
                object : ProducerScope<T>, CoroutineScope by this,
                    SendChannel<T> by channel, ReceiveChannel<T> by channel {

                    override val channel: SendChannel<T> get() = channel
                }

            try {
                producerScope.block()
                channel.close()
            } catch (e: Throwable) {
                channel.close(e)
                throw e
            }
        }

        return channel
    }

    @Test
    fun testFlows_3() = runBlocking<Unit> {
//        withContext(Dispatchers.Unconfined) {
        simpleFlow2().collect { value ->
            log("Collected $value")
        }
//        }
    }

    @Test
    fun testFlows_4() = runBlocking<Unit> {
        val time = measureTimeMillis {
            simpleFlow2()
                .conflate() // conflate emissions, don't process each one - also forces the collector to run in a separate coroutine
                .collect { value ->
                    log("Processing $value")
                    delay(300) // pretend we are processing it for 300 ms
                }
        }

        println("Collected in $time ms")
    }

    fun simpleFlow2(): Flow<Int> = flow {
        for (i in 1..30) {
            Thread.sleep(100) // pretend we are computing it in CPU-consuming way
//            delay(100) // pretend we are computing it in CPU-consuming way
            log("Emitting $i")
            emit(i) // emit next value
        }
    }.flowOn(Dispatchers.Default) // RIGHT way to change context for CPU-consuming code in flow builder

    //endregion

    //region Combining operators

    @Test
    fun testZip() = runBlocking<Unit> {
        val nums = (1..3).asFlow() // numbers 1..3
        val strs = flowOf("one", "two", "three") // strings

        nums.zip(strs) { a, b -> "$a -> $b" } // compose a single string
            .collect { println(it) } // collect and print
    }

    @Test
    fun testCombine() = runBlocking<Unit> {
        val nums = (1..3).asFlow().onEach { delay(300) } // numbers 1..3
        val strs = flowOf("one", "two", "three").onEach { delay(400) } // strings

        nums.combine(strs) { a, b -> "$a -> $b" } // compose a single string
            .collect { println(it) } // collect and print
    }

    @Test
    fun testMerge() = runBlocking<Unit> {
        val nums = (1..3).asFlow().onEach { delay(250) } // numbers 1..3
        val strs = flowOf("one", "two", "three").onEach { delay(400) } // strings

        merge(nums, strs)
            .collect { println("Got: $it") }
    }

    //endregion

    //region flat* operators

    @Test
    fun testFlatMapConcat() = runBlocking<Unit> {
        val startTime = System.currentTimeMillis() // remember the start time

        (1..3).asFlow().onEach { delay(100) } // emit a number every 100 ms
            .flatMapConcat { requestFlow(it) }
            .collect { // collect and print
                println("$it at ${System.currentTimeMillis() - startTime} ms from start")
            }
    }

    @Test
    fun testFlatMapMerge() = runBlocking<Unit> {
        val startTime = System.currentTimeMillis() // remember the start time

        (1..3).asFlow().onEach { delay(100) } // emit a number every 100 ms
            .flatMapMerge { requestFlow(it) } /// equivalent of: map() { requestFlow(it) }.flattenMerge()
            .collect { // collect and print
                println("$it at ${System.currentTimeMillis() - startTime} ms from start")
            }
    }

    @Test
    fun testFlattenMerge() = runBlocking<Unit> {
        val startTime = System.currentTimeMillis() // remember the start time

        (1..3).asFlow().onEach { delay(100) } // emit a number every 100 ms
            .map { requestFlow(it) }
            .flattenMerge()
            .collect { // collect and print
                println("$it at ${System.currentTimeMillis() - startTime} ms from start")
            }
    }

    @Test
    fun testFlatMapLatest() = runBlocking<Unit> {
        val startTime = System.currentTimeMillis() // remember the start time

        (1..3).asFlow().onEach { delay(100) } // emit a number every 100 ms
            .flatMapLatest { requestFlow(it) }
            .collect { // collect and print
                println("$it at ${System.currentTimeMillis() - startTime} ms from start")
            }
    }

    private fun requestFlow(i: Int): Flow<String> = flow {
        emit("$i: First")
        delay(500) // wait 500 ms
        emit("$i: Second")
    }

    //endregion

    //region Lifecycle operators

    @Test
    fun testTryCatchFlow() = runBlocking<Unit> {
        try {
            simpleFlow()
                .map { value ->
                    check(value <= 1) { "Crashed on $value" }
                    "string $value"
                }
                .collect { value -> println(value) }
        } catch (e: Throwable) {
            println("Caught $e")
        }
    }

    @Test
    fun testTryCatchFlow_2() = runBlocking<Unit> { // equivalent of testTryCatchFlow()
        simpleFlow()
            .map { value ->
                check(value <= 1) { "Crashed on $value" }
                "string $value"
            }
            .catch { e -> emit("Caught $e") }
            .collect { value -> println(value) }
    }

    @Test
    fun testOnStartAndOnEach() = runTest {
        withContext(Dispatchers.Default) {
            flowOf("Page 1", "Page 2", "Page 3")
                .onStart { println("Processing pages!") }
                .onEach { println("Emitted $it") }
                .collect { println("Collected $it") }
        }
    }

    @Test
    fun testMyOnStartAndMyOnEach() = runTest {
        withContext(Dispatchers.Default) {
            flowOf("Page 1", "Page 2", "Page 3")
                .myOnStart { println("Processing pages!") }
                .myOnEach { println("Emitted $it") }
                .collect { println("Collected $it") }
        }
    }

    // A simplified custom version of the default .onStart() operator
    fun <T> Flow<T>.myOnStart(
        action: suspend FlowCollector<T>.() -> Unit
    ): Flow<T> = flow {
        action()
        collect(this)
    }

    // A simplified custom version of the default .onEach() operator
    fun <T> Flow<T>.myOnEach(
        action: suspend (T) -> Unit
    ): Flow<T> = flow {
        collect {
            action(it)
            emit(it)
        }
    }

    @Test
    fun testOnEachAndOnCompletion() = runBlocking<Unit> {
        simpleFlow()
            .onEach { value ->
//                check(value <= 1) { "Crashed on $value" }
                println(value)
            }
            .onCompletion { e ->
                println(
                    when (e) {
                        null -> {
                            emit(99) // We can emit an additional value here after the upstream flow completes
                            "Successfully"
                        }
                        else -> "Failed"
                    }
                )
            }
            .catch { e -> println("Caught $e") }
            .collect { println("Collected $it") }
    }

    @Test
    fun testOnEmpty() = runTest {
        withContext(Dispatchers.Default) {
            flowOf("Page 1", "Page 2", "Page 3")
                .onEmpty { println("Doesn't print this because the upstream flow emits values") }
                .collect()

            flowOf<String>()
                .onEmpty { println("No pages to load!") }
                .collect()
        }
    }

    //endregion

    //region Terminal operators

    @Test
    fun testCollect() = runBlocking {
        events()
            .onEach { event -> prn("Event: $event") }
            .collect { prn("Processed $it") } // <--- Collecting the flow waits

        prn("Done")
    }

    @Test
    fun testCollectLatest() = runBlocking {
        events()
            .onEach { event -> prn("Event: $event") }
            .collectLatest {
                prn("Starting to process $it!")

                try {
                    delay(200.milliseconds)
                } catch (e: CancellationException) {
                    prn("Canceled processing $it.")
                    throw e
                }

                prn("Done processing!")
            }

        prn("Done")
    }

    @Test
    fun testFirst() = runBlocking {
        val firstSuitable = events()
            .onEach { event -> prn("Event: $event") }
            .first { it % 2 == 0 }

        prn("firstSuitable = $firstSuitable")
    }

    @Test
    fun testToListEtc() = runTest {
        val intsFlow = flowOf(1, 2, 2, 3)

        val list = intsFlow.toList()
        println("list = $list")
        assertThat(list.size).isEqualTo(4)

        val set = intsFlow.toSet()
        println("set = $set")
        assertThat(set.size).isEqualTo(3)

        intsFlow.map { it * it }.toCollection(set as MutableSet)
        println("updated set = $set")
        assertThat(set.size).isEqualTo(5)
    }

    @Test
    fun testReduceEtc() = runTest {
        // Uses the first emitted value as the starting value
        val reduced = flowOf(1, 2, 3)
            .reduce { accumulator, value ->
                accumulator + value
            }

        println("reduced = $reduced")
        assertThat(reduced).isEqualTo(6)

        // Starts with the provided starting value
        val folded = flowOf(1, 2, 3)
            .fold(2) { accumulator, value ->
                accumulator + value
            }

        println("folded = $folded")
        assertThat(folded).isEqualTo(8)

        // Counts odd numbers
        flowOf(1, 2, 3)
            .count { it % 2 != 0 }
            .also { counted ->
                println("counted = $counted")
                assertThat(counted).isEqualTo(2)
            }
    }

    @Test
    fun testLaunchIn() = runBlocking<Unit> {
        events()
            .onEach { event -> println("Event: $event") }
            .launchIn(this) // <--- Launching the flow in a separate coroutine

        println("Done")
    }

    @Test
    fun testLaunchInWithTimeout() = runBlocking<Unit> {
        withTimeoutOrNull(500) {
            events()
                .onEach { println("Event: $it") }
//                .onEach { if (it == 2) throw RuntimeException("Unexpected error") }
                .onCompletion { ex -> println(if (ex == null) "Successfully" else "Failed") } /// Built-in operator
                .onCompleted { println("Completed") } /// Custom operator
                .catch { cause -> println("Exception: $cause") }
                .launchIn(this) // <--- Launching the flow in a separate coroutine
        }

        println("Done")
    }

    private fun events(): Flow<Int> = (1..3).asFlow().onEach { delay(100) }

    private fun <T> Flow<T>.onCompleted(action: () -> Unit) = flow {
        collect { value -> emit(value) } // reemit all values from the original flow
        action() // this code runs only after the normal completion
    }

    data class Coordinate(val x: Int, val y: Int) {
        companion object {
            fun random() = Coordinate(
                x = (1..100).random(),
                y = (1..100).random()
            )
        }
    }

    class MyScreen(val scope: CoroutineScope) {
        private val _mousePosition = MutableStateFlow<Coordinate>(Coordinate(0, 0))
        val mousePosition get() = _mousePosition.asStateFlow()

        init {
            // Starts collecting the StateFlow in the screen's CoroutineScope
            mousePosition
                .onEach { updateStatusBar() }
                .onCompletion { println("Mouse position collection canceled") }
                .launchIn(scope)
        }

        fun moveMouse(newCoordinate: Coordinate) {
            _mousePosition.value = newCoordinate
        }

        private fun updateStatusBar() {
            println("Mouse is at ${_mousePosition.value}")
        }
    }

    @Test
    fun testLaunchInScopeCancelation() = runBlocking {
        val childScope = createDerivedCoroutineScope()
        val screen = MyScreen(childScope)

        val mouseEventsJob = launch {
            while (true) {
                delay(100.milliseconds)
                screen.moveMouse(Coordinate.random())
            }
        }

        delay(500)
        childScope.cancel()
        println("MyScreen scope canceled")

        println("Wait for new mouse events")
        delay(2000)
        mouseEventsJob.cancel()
        println("mouseEventsJob canceled")
    }

    //endregion

    //region Some other operators

    @Test(expected = CancellationException::class)
    fun testCancellableByDefault() = runBlocking<Unit> {
        flow { (1..5).forEach { emit(it) } }
            .collect { value ->
                if (value == 3) cancel()
                print("$value ") // output: 1 2 3
            }
    }

    @Test(expected = CancellationException::class)
    fun testNotCancellable() = runBlocking<Unit> {
        (1..5).asFlow()
            .collect { value ->
                if (value == 3) cancel()
                print("$value ") // output: 1 2 3 4 5
            }
    }

    @Test(expected = CancellationException::class)
    fun testCancellable() = runBlocking<Unit> {
        (1..5).asFlow()
            .onEach {
                currentCoroutineContext().ensureActive()
            }
            .collect { value ->
                if (value == 3) cancel()
                print("$value ") // output: 1 2 3
            }
    }

    @Test(expected = CancellationException::class)
    fun testCancellable_2() = runBlocking<Unit> { /// equivalent for testCancellable()
        (1..5).asFlow()
            .cancellable()
            .collect { value ->
                if (value == 3) cancel()
                print("$value ") // output: 1 2 3
            }
    }

    @Test
    fun testDelayASecond() = runBlocking<Unit> { /// equivalent for testCancellable()
        (1..3).asFlow()
            .delayASecond()
            .onCompletion { printTimeWithMessage("Done!") }
            .collect { printTimeWithMessage(it.toString()) }
    }

    fun <T> Flow<T>.delayASecond() = flow {
        collect { value -> // collect from the original flow
            delay(1000)    // delay 1 second
            emit(value)    // emit value to the resulting flow
        }
    }

    //endregion

    //region Debug Flow

    @Test
    fun testDebugFlow() = runBlocking {
        log("Start flow")

        simpleFlow3()
            .buffer() /// forces the emitter and collector to run in separate coroutines, thus breaking the flow's sequential execution
//            .flowOn(Dispatchers.Default) /// the results are the same as with buffer(), but in addition, the emitter and collector run on separate threads
//            .onEach { value -> log("OnEach $value") } /// is called in the same thread and coroutine as collect()
            .collect { value ->
                delay(200)
                log("Collect $value")
            }
    }

    private fun simpleFlow3(): Flow<Int> = flow { // flow builder
        log("Flow started")

        for (i in 1..5) {
            delay(100) // pretend we are doing something useful here
            log("Emit $i") /// without buffer() or flowOn(): log() must precede emit(), otherwise Collect will be printed before Emit
            emit(i) // emit next value
//            log("Emit $i")
        }
    }

    //endregion

    //endregion

    //region Channels

    fun CoroutineScope.produceSquares(): ReceiveChannel<Int> = produce {
        for (x in 1..5) send(x * x)
    }

    @Test
    fun testConsumeEach() = runBlocking {
        val squares = produceSquares()
        squares.consumeEach { println(it) }
        println("Done!")
    }

    // Pipelines

    @Test
    fun testPipeline() = runBlocking {
        val numbers = produceNumbers() // produces integers from 1 and on
        val squares = square(numbers) // squares integers

        printTimeWithMessage("Initialized")
        delay(1000)
        printTimeWithMessage("Ready to start")
        delay(1000)

        repeat(5) {
            printTimeWithMessage("Received ${squares.receive()}\n") // print first five
        }

        printTimeWithMessage("Done!") // we are done
        coroutineContext.cancelChildren() // cancel children coroutines

        delay(1000)
        printTimeWithMessage("Ready to finish")
    }

    fun CoroutineScope.produceNumbers() = produce<Int> {
        var x = 1

        while (true) {
            send(x) // infinite stream of integers starting from 1
            printTimeWithMessage("Sent $x")
            x++
        }
    }

    fun CoroutineScope.square(numbers: ReceiveChannel<Int>): ReceiveChannel<Int> = produce {
        for (x in numbers) {
            val y = x * x
            delay(100)
            printTimeWithMessage("Handled $x")
            send(y)
        }
    }

    // Prime numbers with pipeline

    @Test
    fun testPrimesWithPipeline() = runBlocking {
        val primes = mutableListOf<Int>()
        var cur = numbersFrom(2)

        repeat(10) {
            val prime = cur.receive()
            println(prime)
            primes.add(prime)
            cur = filter(cur, prime)
        }

        println("All primes: $primes")
        coroutineContext.cancelChildren() // cancel all children to let main finish
    }

    private fun CoroutineScope.numbersFrom(start: Int) = produce<Int> {
        var x = start
        while (true) {
            println("Send $x to check for")
            send(x++) // infinite stream of integers from start
        }
    }

    private fun CoroutineScope.filter(numbers: ReceiveChannel<Int>, prime: Int) = produce<Int> {
        for (x in numbers) {
            println("Filter $x by the prime $prime")
            if (x % prime != 0) send(x)
        }
    }

    // Prime numbers with iterator

    @Test
    fun testPrimesWithIterator() {
        val primes = mutableListOf<Int>()
        var cur = numbersFromIterator(2)

        repeat(10) {
            val prime = cur.next()
            println(prime)
            primes.add(prime)
            cur = filterIterator(cur, prime)
        }

        println("All primes: $primes")
    }

    private fun numbersFromIterator(start: Int) = iterator<Int> {
        var x = start
        while (true) {
            println("Yield $x to check for")
            yield(x++) // infinite stream of integers from start
        }
    }

    private fun filterIterator(numbers: Iterator<Int>, prime: Int) = iterator<Int> {
        for (x in numbers) {
            println("Filter $x by the prime $prime")
            if (x % prime != 0) yield(x)
        }
    }

    // Fan-out

    @Test
    fun testFanOut() = runBlocking<Unit> {
        val producer = produceIntegers()
        repeat(5) { launchProcessor(it, producer) }
        delay(950)
        producer.cancel() // cancel producer coroutine and thus kill them all
    }

    private fun CoroutineScope.produceIntegers() = produce<Int> {
        var x = 1 // start from 1
        while (true) {
            send(x++) // produce next
            delay(100) // wait 0.1s
        }
    }

    private fun CoroutineScope.launchProcessor(id: Int, channel: ReceiveChannel<Int>) = launch {
        for (msg in channel) {
            println("Processor #$id received $msg")
        }
    }

    // Fan-in

    @Test
    fun testFanIn() = runBlocking {
        val channel = Channel<String>()

        launch { sendString(channel, "foo", 200L) }
        launch { sendString(channel, "BAR!", 500L) }

        repeat(10) { // receive first six
            println(channel.receive())
        }

        coroutineContext.cancelChildren() // cancel all children to let main finish
    }

    private suspend fun sendString(channel: SendChannel<String>, s: String, time: Long) {
        while (true) {
            delay(time)
            channel.send(s)
        }
    }

    // Ticker channels

    @OptIn(ObsoleteCoroutinesApi::class)
    @Test
    fun testTickerChannel() = runBlocking<Unit> {
        val tickerChannel = ticker(delayMillis = 100, initialDelayMillis = 0) // create ticker channel: , mode = TickerMode.FIXED_DELAY
        var nextElement = withTimeoutOrNull(1) { tickerChannel.receive() }
        println("Initial element is available immediately: $nextElement") // no initial delay

        nextElement = withTimeoutOrNull(50) { tickerChannel.receive() } // all subsequent elements have 100ms delay
        println("Next element is not ready in 50 ms: $nextElement")

        nextElement = withTimeoutOrNull(60) { tickerChannel.receive() }
        println("Next element is ready in 100 ms: $nextElement")

        // Emulate large consumption delays
        println("Consumer pauses for 150ms")
        delay(150)
        // Next element is available immediately
        nextElement = withTimeoutOrNull(1) { tickerChannel.receive() }
        println("Next element is available immediately after large consumer delay: $nextElement")
        // Note that the pause between `receive` calls is taken into account and next element arrives faster
        nextElement = withTimeoutOrNull(60) { tickerChannel.receive() }
        println("Next element is ready in 50ms after consumer pause in 150ms: $nextElement")

        tickerChannel.cancel() // indicate that no more elements are needed
    }

    //endregion

    //region Coroutine exceptions handling

    @OptIn(DelicateCoroutinesApi::class)
    @Test
    fun testExceptionPropagation() = runBlocking {
        val job = GlobalScope.launch { // root coroutine with launch
            println("Throwing exception from launch")
            throw IndexOutOfBoundsException() // Will be printed to the console by Thread.defaultUncaughtExceptionHandler
        }

        job.join()
        println("Joined failed job")

        val deferred = GlobalScope.async { // root coroutine with async
            println("Throwing exception from async")
            throw ArithmeticException() // Nothing is printed, relying on user to call await
        }

        try {
            deferred.await()
            @Suppress("UNREACHABLE_CODE")
            println("Unreached")
        } catch (e: ArithmeticException) {
            println("Caught ArithmeticException")
        }
    }

    @Test(expected = ArithmeticException::class)
    fun testCoroutineExceptionHandler() = runBlocking {
        val handler = CoroutineExceptionHandler { _, exception ->
            println("CoroutineExceptionHandler got $exception")
        }

        val job = GlobalScope.launch(handler) { // root coroutine, running in GlobalScope
            throw AssertionError()
        }

        val deferred = GlobalScope.async(handler) { // also root, but async instead of launch
            println("async(handler) is running")
            throw ArithmeticException() // Nothing will be printed, relying on user to call deferred.await()
        }

        joinAll(job, deferred)

        val asyncResult = deferred.await()
        println("asyncResult = $asyncResult")
    }

    @Test
    fun testCoroutineCancelation() = runBlocking {
        val job = launch {
            val child = launch {
                try {
                    delay(Long.MAX_VALUE)
                } finally {
                    println("Child is cancelled")
                }
            }

            yield()
            println("Cancelling child")
            child.cancel()
            child.join()

            yield()
            println("Parent is not cancelled")
        }

        job.join()
    }

    @Test
    fun testHandleOriginalExceptionByParent() = runBlocking {
        val handler = CoroutineExceptionHandler { _, exception ->
            println("CoroutineExceptionHandler got $exception")
        }

        val job = GlobalScope.launch(handler) {
            launch { // the first child
                try {
                    delay(Long.MAX_VALUE)
                } finally {
                    withContext(NonCancellable) {
                        println("Children are cancelled, but exception is not handled until all children terminate")
                        delay(100)
                        println("The first child finished its non cancellable block")
                    }
                }
            }

            launch { // the second child
                delay(10)
                println("Second child throws an exception")
                throw ArithmeticException()
            }
        }

        job.join()
    }

    @OptIn(DelicateCoroutinesApi::class)
    @Test
    fun testExceptionsAggregation() = runBlocking {
        val handler = CoroutineExceptionHandler { _, exception ->
            println("CoroutineExceptionHandler got $exception with suppressed ${exception.suppressed.contentToString()}")
        }

        val job = GlobalScope.launch(handler) {
            launch {
                try {
                    delay(Long.MAX_VALUE) // it gets cancelled when another sibling fails with IOException
                } finally {
                    throw ArithmeticException() // the second exception
                }
            }

            launch {
                delay(100)
                throw IOException() // the first exception
            }

            delay(Long.MAX_VALUE)
        }

        job.join()
    }

    @Test
    fun testUnwrappingOfCancelationException() = runBlocking {
        val handler = CoroutineExceptionHandler { _, exception ->
            println("CoroutineExceptionHandler got $exception")
        }

        val job = GlobalScope.launch(handler) {
            val innerJob = launch { // all this stack of coroutines will get cancelled
                launch {
                    launch {
                        throw IOException() // the original exception
                    }
                }
            }

            try {
                innerJob.join()
            } catch (e: CancellationException) {
                println("Rethrowing CancellationException with original cause")
                throw e // cancellation exception is rethrown, yet the original IOException gets to the handler
            }
        }

        job.join()
    }

    @Test
    fun testSupervisorJob() = runBlocking {
        val supervisor = SupervisorJob()

        with(CoroutineScope(coroutineContext + supervisor)) {
            // launch the first child -- its exception is ignored for this example (don't do this in practice!)
            val firstChild = launch(CoroutineExceptionHandler { _, _ ->  }) {
                println("The first child is failing")
                throw AssertionError("The first child is cancelled")
            }

            // launch the second child
            val secondChild = launch {
                firstChild.join()
                // Cancellation of the first child is not propagated to the second child
                println("The first child is cancelled: ${firstChild.isCancelled}, but the second one is still active")

                try {
                    delay(Long.MAX_VALUE)
                } finally {
                    // But cancellation of the supervisor is propagated
                    println("The second child is cancelled because the supervisor was cancelled")
                }
            }

            // wait until the first child fails & completes
            firstChild.join()

            println("Cancelling the supervisor")
            supervisor.cancel()
            secondChild.join()
        }
    }

    @Test
    fun testSupervisorScope() = runBlocking {
        try {
            supervisorScope { /// There is no difference between using supervisorScope and coroutineScope, because in both cases an exception in the root coroutine cancels all children.
//            coroutineScope {
                val child = launch {
                    try {
                        println("The child is sleeping")
                        delay(Long.MAX_VALUE)
                    } catch (ex: CancellationException) {
                        println("The child caught CancellationException")
                    } finally {
                        println("The child is cancelled")
                    }
                }

                // Give our child a chance to execute and print using yield
                yield()
                println("Throwing an exception from the scope")
                throw AssertionError()
            }
        } catch(e: AssertionError) {
            println("Caught an assertion error")
        }
    }

    @Test
    fun testSupervisorScope_2() = runBlocking {
        val handler = CoroutineExceptionHandler { _, exception ->
            println("CoroutineExceptionHandler got $exception")
        }

        supervisorScope {
//        coroutineScope { /// Using coroutineScope instead of supervisorScope causes test failure with an AssertionError exception.
            val child = launch(handler) {
                println("The child throws an exception")
                throw AssertionError()
            }

            println("The scope is completing")
        }

        println("The scope is completed")
    }

    @Test
    fun testCoroutineExceptionHandler_emptyScopeJob() = runTest {
        launchInScopeWithExceptionHandler(EmptyCoroutineContext)
    }

    @Test
    fun testCoroutineExceptionHandler_scopeJob() = runTest {
        launchInScopeWithExceptionHandler(Job())
    }

    @Test
    fun testCoroutineExceptionHandler_scopeJobWithParent() = runTest {
        assertFailsWith<RuntimeException> {
            coroutineScope {
                launchInScopeWithExceptionHandler(Job(coroutineContext.job))
            }
        }.run {
            println("FAIL: $this")
            assertThat(message).isEqualTo("Unexpected error in launch")
        }
    }

    @Test
    fun testCoroutineExceptionHandler_scopeJobWithParent_2() = runTest {
        try {
            coroutineScope {
                launchInScopeWithExceptionHandler(Job(coroutineContext.job))
            }
        } catch (ex: RuntimeException) {
            println("CATCH: $ex")
            assertThat(ex.message).isEqualTo("Unexpected error in launch")
        }
    }

    @Test
    fun testCoroutineExceptionHandler_scopeSupervisorJob() = runTest {
        launchInScopeWithExceptionHandler(SupervisorJob())
    }

    @Test
    fun testCoroutineExceptionHandler_scopeSupervisorJobWithParent() = runTest {
        launchInScopeWithExceptionHandler(SupervisorJob(coroutineContext.job))
    }

    private suspend fun launchInScopeWithExceptionHandler(scopeContext: CoroutineContext) {
        val handler = CoroutineExceptionHandler { context, exception ->
            println("${context[CoroutineName]} caught error: ${exception.message}")
        }

        val scope = CoroutineScope(scopeContext + handler)

        scope.launch(CoroutineName("MyLaunch1")) {
            println("Throw exception in launch")
            throw RuntimeException("Unexpected error in launch")
        }.join()

        scope.launch(CoroutineName("MyLaunch2")) {
            async {
                println("Throw exception in async")
                throw RuntimeException("Unexpected error in async")
            }.await()
        }.join()

        // This is necessary to successfully complete the test if the scope job has a parent job
        (scopeContext[Job] as? CompletableJob)?.run { complete() }

        println("Finish")
    }

    //endregion

    //region Catch exception

    private val coroutineExceptionHandler = CoroutineExceptionHandler { _, exception ->
        println("CoroutineExceptionHandler got $exception")
    }

    @Test
    fun testCatchException() = runTest { /// Ends with success. Catches an exception.
        try {
            throw AssertionError("Test error")
        } catch (ex: AssertionError) {
            println("Caught exception: $ex")
        }
    }

    @Test
    fun testCatchExceptionInLaunch() = runTest { /// Ends with failure. Does not catch an exception.
        try {
            launch {
                throw AssertionError("Launch error")
            }
        } catch (ex: AssertionError) {
            println("Caught exception: $ex")
        }
    }

    @Test
    fun testCatchExceptionInScopedLaunch() = runTest { /// Ends with success. Catches an exception.
        try {
            coroutineScope {
                launch {
                    throw AssertionError("Scoped Launch error")
                }
            }
        } catch (ex: AssertionError) {
            println("Caught exception: $ex")
        }
    }

    @Test
    fun testCatchExceptionInSupervisorScopedLaunch() = runTest { /// Ends with success. Catches an exception, but in CoroutineExceptionHandler.
        try {
            supervisorScope {
                launch(coroutineExceptionHandler) {
                    throw AssertionError("Supervisor Scoped Launch error")
                }
            }
        } catch (ex: AssertionError) {
            println("Caught exception: $ex")
        }
    }

    @Test
    fun testCatchExceptionInScopedLaunch_Alt() = runTest { /// Ends with success. Catches an exception, but in CoroutineExceptionHandler.
        try {
            CoroutineScope(Job() + coroutineExceptionHandler).launch {
                throw AssertionError("Alt Scoped Launch error")
            }
        } catch (ex: AssertionError) {
            println("Caught exception: $ex")
        }
    }

    @Test
    fun testCatchExceptionInAsync() = runTest { /// Ends with failure. Catches an exception.
        try {
            async {
                throw AssertionError("Async error")
            }.await()
        } catch (ex: AssertionError) {
            println("Caught exception: $ex")
        }
    }

    @Test
    fun testCatchExceptionInScopedAsync() = runTest { /// Ends with success. Catches an exception.
        try {
            coroutineScope {
                async {
                    throw AssertionError("Scoped Async error")
                }.await()
            }
        } catch (ex: AssertionError) {
            println("Caught exception: $ex")
        }
    }

    @Test
    fun testCatchExceptionInSupervisorScopedAsync() = runTest { /// Ends with success. Catches an exception, but NOT in CoroutineExceptionHandler.
        try {
            supervisorScope {
                async(coroutineExceptionHandler) {
                    throw AssertionError("Supervisor Scoped Async error")
                }.await()
            }
        } catch (ex: AssertionError) {
            println("Caught exception: $ex")
        }
    }

    @Test
    fun testCatchExceptionInScopedAsync_Alt() = runTest { /// Ends with success. Catches an exception, but NOT in CoroutineExceptionHandler.
        try {
            CoroutineScope(Job() + coroutineExceptionHandler).async {
                throw AssertionError("Alt Scoped Async error")
            }.await()
        } catch (ex: AssertionError) {
            println("Caught exception: $ex")
        }
    }

    //endregion

    //region Shared mutable state and concurrency

    private var lastUsedJob: Job? = null
    private val jobSwitchCounter: AtomicInteger = AtomicInteger()

    suspend fun massiveRun(action: suspend () -> Unit) {
        val n = 100  // number of coroutines to launch
        val k = 1000 // times an action is repeated by each coroutine

        val time = measureTimeMillis {
            coroutineScope { // scope for coroutines
                repeat(n) {
                    launch {
                        repeat(k) {
                            action()

                            val usedJob = this@launch.coroutineContext.job
                            if (usedJob != lastUsedJob) {
                                jobSwitchCounter.incrementAndGet()
                                lastUsedJob = usedJob
                            }

                            // Use yield() to ensure concurrency within a single execution thread.
                            // But this can significantly increase execution time in some use cases.
//                            yield()
                        }
                    }
                }
            }
        }

        println("Completed ${n * k} actions in $time ms")
        println("jobSwitchCounter = $jobSwitchCounter")
    }

    var counter = 0

    @Test
    fun testUnsafeConcurrency() = runBlocking {
        withContext(Dispatchers.Default) {
            massiveRun {
                counter++
            }
        }

        println("Counter = $counter")
    }

    val atomicCounter = AtomicInteger()

    @Test
    fun testSafeConcurrencyWithAtomicInteger() = runBlocking {
        withContext(Dispatchers.Default) {
            massiveRun {
                atomicCounter.incrementAndGet()
            }
        }

        println("Counter = $atomicCounter")
    }

    val counterContext = newSingleThreadContext("CounterContext")

    @Test
    fun testSafeConcurrencyWithThreadConfinement() = runBlocking {
        /// 20 times slower than the atomic approach
        withContext(Dispatchers.Default) {
            massiveRun {
                // confine each increment to a single-threaded context
                withContext(counterContext) {
                    counter++
                }
            }
        }

        println("Counter = $counter")
    }

    val mutex = Mutex()

    @Test
    fun testSafeConcurrencyWithMutex() = runBlocking {
        /// 10 times slower than the atomic approach
        withContext(Dispatchers.Default) {
            massiveRun {
                // protect each increment with lock
                mutex.withLock {
                    counter++
                }
            }
        }

        println("Counter = $counter")
    }

    @Test
    fun testNoConcurrencyInSingleThreadContext() = runBlocking {
        withContext(counterContext) {
            massiveRun {
                counter++
            }
        }

        println("Counter = $counter")
    }

    private suspend fun distributedCounterIncrement() {
        val currentCounter = counter
        yield()
        counter = currentCounter + 1
    }

    @Test
    fun testSafeConcurrencyWithThreadConfinement_2() = runBlocking {
        withContext(Dispatchers.Default) {
            massiveRun {
                // Confine each increment to a single-threaded context.
                // But this doesn't guarantee atomicity of operation and may lead to a wrong result.
                withContext(counterContext) {
                    distributedCounterIncrement()
                }
            }
        }

        println("Counter = $counter")
    }

    @Test
    fun testSafeConcurrencyWithMutex_2() = runBlocking {
        withContext(Dispatchers.Default) {
            massiveRun {
                // Protect each increment with lock.
                // This should work in most cases.
                mutex.withLock {
                    distributedCounterIncrement()
                }
            }
        }

        println("Counter = $counter")
    }

    @Test
    fun testNoConcurrencyInSingleThreadContext_2() = runBlocking {
        // Even this doesn't work because it doesn't guarantee atomicity of the operation.
        withContext(counterContext) {
            massiveRun {
                distributedCounterIncrement()
            }
        }

        println("Counter = $counter")
    }

    //endregion

    //region Select expression

    fun CoroutineScope.fizz() = produce<String> {
        while (true) { // sends "Fizz" every 500 ms
            delay(500)
            send("Fizz")
        }
    }

    fun CoroutineScope.buzz() = produce<String> {
        while (true) { // sends "Buzz!" every 1000 ms
            delay(1000)
            send("Buzz!")
        }
    }

    suspend fun selectFizzBuzz(fizz: ReceiveChannel<String>, buzz: ReceiveChannel<String>) {
        select<Unit> { // <Unit> means that this select expression does not produce any result
            fizz.onReceive { value ->  // this is the first select clause
                println("fizz -> '$value'")
            }

            buzz.onReceive { value ->  // this is the second select clause
                println("buzz -> '$value'")
            }
        }
    }

    @Test
    fun testSelectFizzBuzz() = runBlocking<Unit> {
        val fizz = fizz()
        val buzz = buzz()

        repeat(20) {
            selectFizzBuzz(fizz, buzz)
        }

        coroutineContext.cancelChildren() // cancel fizz & buzz coroutines
    }

    // Selecting on close

    suspend fun selectAorB(a: ReceiveChannel<String>, b: ReceiveChannel<String>): String =
        select<String> {
            a.onReceiveCatching { it ->
                val value = it.getOrNull()
                if (value != null) {
                    "a -> '$value'"
                } else {
                    "Channel 'a' is closed"
                }
            }
            b.onReceiveCatching { it ->
                val value = it.getOrNull()
                if (value != null) {
                    "b -> '$value'"
                } else {
                    "Channel 'b' is closed"
                }
            }
        }

    @Test
    fun testSelectAorB() = runBlocking<Unit> {
        val a = produce<String> {
            repeat(4) { send("Hello $it") }
        }

        val b = produce<String> {
            repeat(4) { send("World $it") }
        }

        repeat(10) { // print first eight results
            println(selectAorB(a, b))
        }

        coroutineContext.cancelChildren()
    }

    // Selecting to send

    private fun CoroutineScope.produceNumbers(side: SendChannel<Int>) = produce<Int> {
        for (num in 1..10) { // produce 10 numbers from 1 to 10
            delay(100) // every 100 ms
            select<Unit> {
                onSend(num) {} // Send to the primary channel
                side.onSend(num) {} // or to the side channel
            }
        }
    }

    @Test
    fun testSelectingToSend() = runTest {
        val side = Channel<Int>() // allocate side channel

        launch { // this is a very fast consumer for the side channel
            side.consumeEach { println("Side channel has $it") }
        }

        produceNumbers(side).consumeEach {
            println("Consuming $it")
            delay(250) // let us digest the consumed number properly, do not hurry
        }

        println("Done consuming")
        coroutineContext.cancelChildren()
    }

    // Selecting deferred values

    private fun CoroutineScope.asyncString(time: Int) = async {
        delay(time.toLong())
        "Waited for $time ms"
    }

    private fun CoroutineScope.asyncStringsList(): List<Deferred<String>> {
        val random = Random(3)
        return List(12) { asyncString(random.nextInt(1000)) }
    }

    @Test
    fun testSelectingDeferredValues() = runTest {
        val list = asyncStringsList()

        val result = select<String> {
            list.withIndex().forEach { (index, deferred) ->
                deferred.onAwait { answer ->
                    "Deferred $index produced answer '$answer'"
                }
            }
        }

        println(result)
        val countActive = list.count { it.isActive }
        println("$countActive coroutines are still active")
    }

    // Switch over a channel of deferred values

    fun CoroutineScope.switchMapDeferreds(input: ReceiveChannel<Deferred<String>>) = produce<String> {
        var current = input.receive() // start with first received deferred value
        while (isActive) { // loop while not cancelled/closed
            val next = select<Deferred<String>?> { // return next deferred value from this select or null
                input.onReceiveCatching { update ->
                    update.getOrNull()
                }
                current.onAwait { value ->
                    send(value) // send value that current deferred has produced
                    input.receiveCatching().getOrNull() // and use the next deferred from the input channel
                }
            }
            if (next == null) {
                println("Channel was closed")
                break // out of loop
            } else {
                current = next
            }
        }
    }

    fun CoroutineScope.asyncString(str: String, time: Long) = async {
        delay(time)
        str
    }

    @Test
    fun testSwitchMapDeferreds() = runBlocking<Unit> {
        val chan = Channel<Deferred<String>>() // the channel for test

        launch { // launch printing coroutine
            for (s in switchMapDeferreds(chan))
                println(s) // print each received string
        }

        chan.send(asyncString("BEGIN", 100))
        delay(200) // enough time for "BEGIN" to be produced
        chan.send(asyncString("Slow", 500))
        delay(100) // not enough time to produce slow
        chan.send(asyncString("Replace", 100))
        delay(500) // give it time before the last one
        chan.send(asyncString("END", 500))
        delay(1000) // give it time to process
        chan.close() // close the channel ...
        delay(500) // and wait some time to let it finish
    }

    //endregion

    //region Helper functions

    private fun printTimeWithMessage(message: Any? = null) {
        val currentTimeString = getCurrentTimeString()
        val messageString = (message ?: "").toString()

        println("$currentTimeString $messageString")
    }

    private fun getCurrentTimeString() =
        DateTimeUtils.dateTimeToString(DateTime.now(), INTERNATIONAL_TIME_FORMATTER_MILLIS)

    private fun log(message: Any?) {
        println("${getCurrentTimeString()} [${Thread.currentThread().name}] $message")
    }

    //endregion

}