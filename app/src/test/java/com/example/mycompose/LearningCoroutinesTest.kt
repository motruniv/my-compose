package com.example.mycompose

import com.example.mycompose.utils.DateTimeUtils
import com.example.mycompose.utils.INTERNATIONAL_TIME_FORMATTER_MILLIS
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.*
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
import org.junit.Test
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread
import kotlin.system.measureTimeMillis

@OptIn(ExperimentalCoroutinesApi::class, DelicateCoroutinesApi::class)
class LearningCoroutinesTest {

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
        delay(1000L)
        return 13
    }

    suspend fun doSomethingUsefulTwo(): Int {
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

            println("The answer is ${one.await() + two.await()}")
        }

        println("Completed in $time ms")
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

    //endregion

    //region Coroutine context and dispatchers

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

    @OptIn(ExperimentalStdlibApi::class)
    @Test
    fun logCurrentDispatcher() = runTest {
        val dispatcher = coroutineContext[CoroutineDispatcher]!!
        println("dispatcher = $dispatcher")
        println("currentThread = ${Thread.currentThread().name}")
    }

    //endregion

    //region Asynchronous Flow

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
                    delay(300) // pretend we are processing it for 300 ms
//                    println(value)
                    log(value)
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
            .flatMapLatest { requestFlow(it) } /// equivalent of: map() { requestFlow(it) }.flattenMerge()
            .collect { // collect and print
                println("$it at ${System.currentTimeMillis() - startTime} ms from start")
            }
    }

    private fun requestFlow(i: Int): Flow<String> = flow {
        emit("$i: First")
        delay(500) // wait 500 ms
        emit("$i: Second")
    }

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
    fun testOnEachAndOnCompletion() = runBlocking<Unit> {
        simpleFlow()
            .onEach { value ->
//                check(value <= 1) { "Crashed on $value" }
                println(value)
            }
            .onCompletion { e ->
                println(
                    when (e) {
                        null -> "Successfully"
                        else -> "Failed"
                    }
                )
            }
            .catch { e -> println("Caught $e") }
            .collect()
    }

    @Test
    fun testCollect() = runBlocking<Unit> {
        events()
            .onEach { event -> println("Event: $event") }
            .collect() // <--- Collecting the flow waits

        println("Done")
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
        withTimeoutOrNull(350) {
            events()
                .onEach { println("Event: $it") }
                .onCompletion { ex -> println(if (ex == null) "Successfully" else "Failed") } /// Built-in operator
                .onCompleted { println("Completed") } /// Custom operator
                .launchIn(this) // <--- Launching the flow in a separate coroutine
        }

        println("Done")
    }

    private fun events(): Flow<Int> = (1..3).asFlow().onEach { delay(100) }

    private fun <T> Flow<T>.onCompleted(action: () -> Unit) = flow {
        collect { value -> emit(value) } // reemit all values from the original flow
        action() // this code runs only after the normal completion
    }

    @Test
    fun testNotCancellable() = runBlocking<Unit> {
        (1..5).asFlow()
            .collect { value ->
                if (value == 3) cancel()
                print("$value ") // output: 1 2 3 4 5
            }
    }

    @Test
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

    @Test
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

    /// Debug Flow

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
//            log("Emit $i") /// without buffer() or flowOn(): log() must precede emit(), otherwise Collect will be printed before Emit
            emit(i) // emit next value
            log("Emit $i'")
        }
    }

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

    @Test
    fun testSupervisorScope() = runBlocking {
        try {
            supervisorScope { /// There is no difference between using of supervisorScope and coroutineScope. Why? Maybe due to incorrect use of supervisorScope.
//            coroutineScope {
                val child = launch {
                    try {
                        println("The child is sleeping")
                        delay(Long.MAX_VALUE)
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

    suspend fun massiveRun(action: suspend () -> Unit) {
        val n = 100  // number of coroutines to launch
        val k = 1000 // times an action is repeated by each coroutine

        val time = measureTimeMillis {
            coroutineScope { // scope for coroutines
                repeat(n) {
                    launch {
                        repeat(k) { action() }
                    }
                }
            }
        }

        println("Completed ${n * k} actions in $time ms")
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