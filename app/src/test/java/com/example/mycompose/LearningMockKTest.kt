package com.example.mycompose

import com.example.mycompose.LearningMockKTest.TestableService.Companion.DATA_FROM_DB
import com.example.mycompose.LearningMockKTest.TestableService.Companion.SOMETHING_ELSE
import com.example.mycompose.intro_coroutines.tasks.getLoadingReposError
import com.example.mycompose.intro_coroutines.tasks.getUnexpectedError
import com.example.mycompose.test_utils.core.prn
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.runs
import io.mockk.slot
import io.mockk.spyk
import io.mockk.unmockkStatic
import io.mockk.verify
import io.mockk.verifySequence
import org.junit.Assert.assertEquals
import org.junit.Test

class LearningMockKTest {

    class TestableService {
        companion object {
            const val DATA_FROM_DB = "Data from DB"
            const val SOMETHING_ELSE = "Something else"
        }

        fun getDataFromDb(testParameter: String): String {
            return DATA_FROM_DB
        }

        fun getSomethingElse(testParameter: String): String {
            return SOMETHING_ELSE
        }

        fun doSomeWork(tasks: MutableList<String>) {
            prn("Do some work")
            tasks.lastOrNull()?.let { check(it) }
            tasks += "Done!"
        }

        private fun check(param: String) {
            prn("Check $param ...")
        }
    }

    private val expectedParam = "Expected Param"
    private val expectedOutput = "Expected Output"
    private val errorOutput = "Error"

    @Test
    fun testService() {
        // given
        val service = TestableService()
        val tasks = mutableListOf<String>()

        // when
        val data = service.getDataFromDb(expectedParam)
        val something = service.getSomethingElse(expectedParam)
        service.doSomeWork(tasks)

        // then
        assertEquals(DATA_FROM_DB, data)
        assertEquals(SOMETHING_ELSE, something)
        assertEquals(1, tasks.size)
    }

    @Test
    fun testServiceMock() {
        // given
        val service = mockk<TestableService>()
        val tasks = mutableListOf<String>()
        every { service.getDataFromDb(expectedParam) } returns expectedOutput
        every { service.doSomeWork(any()) } just runs

        // when
        val data = service.getDataFromDb(expectedParam)
        val something = try { service.getSomethingElse(expectedParam) } catch (ex: Exception) { errorOutput }
        service.doSomeWork(tasks)

        // then
        verify {
            service.getDataFromDb(expectedParam)
            service.getSomethingElse(any())
            service.doSomeWork(any())
        }

        assertEquals(expectedOutput, data)
        assertEquals(errorOutput, something)
        assertEquals(0, tasks.size)
    }

    @Test
    fun testServiceRelaxedMock() {
        // given
        val service = mockk<TestableService>(relaxed = true)
        val tasks = mutableListOf<String>()
        every { service.getDataFromDb(expectedParam) } returns expectedOutput
        every { service.doSomeWork(any()) } answers { callOriginal() }

        // when
        val data = service.getDataFromDb(expectedParam)
        val something = service.getSomethingElse(expectedParam)
        service.doSomeWork(tasks)

        // then
        verify {
            service.getDataFromDb(expectedParam)
            service.getSomethingElse(any())
            service.doSomeWork(any())
        }

        assertEquals(expectedOutput, data)
        assertEquals("", something)
        assertEquals(1, tasks.size)
    }

    @Test
    fun testServiceSpy() {
        // given
        val service = spyk<TestableService>()
        val tasks = mutableListOf<String>()
        every { service.getDataFromDb(expectedParam) } returns expectedOutput

        // when
        val data = service.getDataFromDb(expectedParam)
        val something = service.getSomethingElse(expectedParam)
        service.doSomeWork(tasks)

        // then
        verify {
            service.getDataFromDb(expectedParam)
            service.getSomethingElse(any())
            service.doSomeWork(any())
        }

        assertEquals(expectedOutput, data)
        assertEquals(SOMETHING_ELSE, something)
        assertEquals(1, tasks.size)
    }

    @Test
    fun testCaptureParams() {
        // given
        val service = mockk<TestableService>()
        val params = mutableListOf<String>()
        every { service.getDataFromDb(capture(params)) } returns expectedOutput

        // when
        service.getDataFromDb(expectedParam)
        val newExpectedParam = "New ${expectedParam.lowercase()}"
        service.getDataFromDb(newExpectedParam)

        // then
        assertEquals(2, params.size)
        assertEquals(expectedParam, params[0])
        assertEquals(newExpectedParam, params[1])
    }

    @Test
    fun testAnswers() {
        val service = mockk<TestableService>()

        every { service.getDataFromDb(any()) } answers {
            val param = it.invocation.args[0] as String

            when {
                param == expectedParam -> expectedOutput
                param.isNotBlank() -> callOriginal()
                else -> ""
            }
        }

        val result1 = service.getDataFromDb(expectedParam)
        val result2 = service.getDataFromDb("Not $expectedParam")
        val result3 = service.getDataFromDb(" ")

        assertEquals(expectedOutput, result1)
        assertEquals(DATA_FROM_DB, result2)
        assertEquals("", result3)
    }

    @Test
    fun testPrivateCalls() {
        val service = spyk<TestableService>(recordPrivateCalls = true)
        val tasks = mutableListOf("Task1", "Task2")
        val slot = slot<String>()

        service.doSomeWork(tasks)

        verifySequence {
            service.doSomeWork(any())
            service["check"](capture(slot))
        }

        val passedParam = slot.captured
        assertEquals("Task2", passedParam)
        prn("Call to private function: check(\"$passedParam\")")
    }

    @Test
    fun testMockkStatic() {
        val classFile = "com.example.mycompose.intro_coroutines.tasks.RequestErrorsKt"
        val org = "MyOrg"

        prn("Original error: ${getLoadingReposError(org)}")

        mockkStatic(classFile)
        every { getLoadingReposError(any()) } returns Throwable("test error")

        prn("Mocked error: ${getLoadingReposError(org)}")
        val unexpectedError = getUnexpectedError()

        verify(exactly = 1) {
            getUnexpectedError()
            getLoadingReposError(org)
        }

        verifySequence {
            getLoadingReposError(org)
            getUnexpectedError()
        }

        assertEquals("unexpected error", unexpectedError.message)

        unmockkStatic(classFile)
    }
}