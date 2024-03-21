/*
 * Copyright (C) 2023 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.example.mycompose.racetracker

import com.example.mycompose.racetracker.ui.RaceParticipant
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RaceParticipantTest {

    private val raceParticipant = RaceParticipant(
        name = "Test",
        maxProgress = 100,
        progressDelayMillis = 500L,
        initialProgress = 0,
        progressIncrement = 3
    )

    @Test
    fun raceParticipant_RaceStarted_ProgressUpdated() = runTest {
        val runningTimeMillis = raceParticipant.progressDelayMillis
        val expectedProgress = raceParticipant.progressAfterTime(runningTimeMillis)
        launch { raceParticipant.run() }

        advanceTimeBy(runningTimeMillis)
        runCurrent()
        assertEquals(expectedProgress, raceParticipant.currentProgress)
    }

    @Test
    fun raceParticipant_RaceFinished_ProgressUpdated() = runTest {
        val timeToFinish = raceParticipant.timeToFinish()
        launch { raceParticipant.run() }

        advanceTimeBy(timeToFinish)
        runCurrent()
        assertEquals(100, raceParticipant.currentProgress)
    }

    @Test
    fun raceParticipant_RacePaused_ProgressUpdated() = runTest {
        val runningTimeMillis = 5 * raceParticipant.progressDelayMillis
        val expectedProgress = raceParticipant.progressAfterTime(runningTimeMillis)
        val racerJob = launch { raceParticipant.run() }

        advanceTimeBy(runningTimeMillis)
        runCurrent()
        racerJob.cancelAndJoin()
        assertEquals(expectedProgress, raceParticipant.currentProgress)

        advanceTimeBy(runningTimeMillis)
        runCurrent()
        assertEquals(expectedProgress, raceParticipant.currentProgress)
    }

    @Test
    fun raceParticipant_RacePausedAndResumed_ProgressUpdated() = runTest {
        val runningTimeMillis = 7 * raceParticipant.progressDelayMillis
        val progressPerLaunch = raceParticipant.progressAfterTime(runningTimeMillis)

        repeat(2) {
            val racerJob = launch { raceParticipant.run() }

            advanceTimeBy(runningTimeMillis)
            runCurrent()
            racerJob.cancelAndJoin()
        }

        val expectedProgress = if (progressPerLaunch * 2 < raceParticipant.maxProgress) progressPerLaunch * 2 else raceParticipant.maxProgress
        assertEquals(expectedProgress, raceParticipant.currentProgress)
    }

    @Test(expected = IllegalArgumentException::class)
    fun raceParticipant_ProgressIncrementZero_ExceptionThrown() = runTest {
        RaceParticipant(name = "Progress Test", progressIncrement = 0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun raceParticipant_MaxProgressZero_ExceptionThrown() {
        RaceParticipant(name = "Progress Test", maxProgress = 0)
    }

    //region Tests for extensions

    @Test
    fun raceParticipant_timeToFinish_returnsExpectedValue() {
        var testParticipant = RaceParticipant(name = "Test", progressIncrement = 1, progressDelayMillis = 10)
        assertThat(testParticipant.timeToFinish()).isEqualTo(100 * 10)

        testParticipant = RaceParticipant(name = "Test", progressIncrement = 2, progressDelayMillis = 10)
        assertThat(testParticipant.timeToFinish()).isEqualTo(50 * 10)

        testParticipant = RaceParticipant(name = "Test", progressIncrement = 3, progressDelayMillis = 10)
        assertThat(testParticipant.timeToFinish()).isEqualTo(34 * 10)
    }

    @Test
    fun raceParticipant_progressAfterTime_returnsExpectedValue() {
        var testParticipant = RaceParticipant(name = "Test", progressIncrement = 1, progressDelayMillis = 10)
        assertThat(testParticipant.progressAfterTime(50)).isEqualTo(5)
        assertThat(testParticipant.progressAfterTime(55)).isEqualTo(5)
        assertThat(testParticipant.progressAfterTime(60)).isEqualTo(6)
        assertThat(testParticipant.progressAfterTime(1100)).isEqualTo(100)

        testParticipant = RaceParticipant(name = "Test", progressIncrement = 3, progressDelayMillis = 10)
        assertThat(testParticipant.progressAfterTime(50)).isEqualTo(15)
        assertThat(testParticipant.progressAfterTime(55)).isEqualTo(15)
        assertThat(testParticipant.progressAfterTime(60)).isEqualTo(18)
        assertThat(testParticipant.progressAfterTime(400)).isEqualTo(100)
    }

    //endregion

}
