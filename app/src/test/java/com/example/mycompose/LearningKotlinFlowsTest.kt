package com.example.mycompose

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mycompose.marsphotos.rules.TestDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class LearningKotlinFlowsTest {

    //region Continuous collection during a test

    class Repository(private val dataSource: DataSource) {
        fun scores(): Flow<Int> {
            return dataSource.counts().map { it * 10 }
        }
    }

    class FakeDataSource : DataSource {
        private val flow = MutableSharedFlow<Int>()
        suspend fun emit(value: Int) = flow.emit(value)
        override fun counts(): Flow<Int> = flow
    }

    interface DataSource {
        fun counts(): Flow<Int>
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun continuouslyCollect() = runTest {
        val dataSource = FakeDataSource()
        val repository = Repository(dataSource)

        val values = mutableListOf<Int>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            repository.scores().toList(values)
        }

        dataSource.emit(1)
        assertEquals(10, values[0]) // Assert on the list contents

        dataSource.emit(2)
        dataSource.emit(3)
        assertEquals(30, values[2])

        assertEquals(3, values.size) // Assert the number of items collected
    }

    //endregion

    //region Testing StateFlow

    @get:Rule
    val testDispatcher = TestDispatcherRule()

    class MyViewModel(private val myRepository: MyRepository) : ViewModel() {
        private val _score = MutableStateFlow(0)
        val score: StateFlow<Int> = _score.asStateFlow()

        fun initialize() {
            viewModelScope.launch {
                myRepository.scores().collect { score ->
                    _score.value = score
                }
            }
        }
    }

    class FakeRepository : MyRepository {
        private val flow = MutableSharedFlow<Int>()
        suspend fun emit(value: Int) = flow.emit(value)
        override fun scores(): Flow<Int> = flow
    }

    interface MyRepository {
        fun scores(): Flow<Int>
    }

    @Test
    fun testHotFakeRepository() = runTest {
        val fakeRepository = FakeRepository()
        val viewModel = MyViewModel(fakeRepository)

        assertEquals(0, viewModel.score.value) // Assert on the initial value

        // Start collecting values from the Repository
        viewModel.initialize()

        // Then we can send in values one by one, which the ViewModel will collect
        fakeRepository.emit(1)
        assertEquals(1, viewModel.score.value)

        fakeRepository.emit(2)
        fakeRepository.emit(3)
        assertEquals(3, viewModel.score.value) // Assert on the latest value
    }

    //endregion

    //region Working with StateFlows created by stateIn

    class MyViewModelWithStateIn(myRepository: MyRepository) : ViewModel() {
        val score: StateFlow<Int> = myRepository.scores()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun testLazilySharingViewModel() = runTest {
        val fakeRepository = FakeRepository()
        val viewModel = MyViewModelWithStateIn(fakeRepository)

        // Create an empty collector for the StateFlow
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.score.collect()
        }

        assertEquals(0, viewModel.score.value) // Can assert initial value

        // Trigger-assert like before
        fakeRepository.emit(1)
        assertEquals(1, viewModel.score.value)

        fakeRepository.emit(2)
        fakeRepository.emit(3)
        assertEquals(3, viewModel.score.value)
    }

    //endregion

}