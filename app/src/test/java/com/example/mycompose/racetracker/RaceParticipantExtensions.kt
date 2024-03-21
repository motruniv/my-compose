package com.example.mycompose.racetracker

import com.example.mycompose.racetracker.ui.RaceParticipant
import kotlin.math.ceil
import kotlin.math.floor

fun RaceParticipant.timeToFinish(): Long {
    return ceil(1f * (maxProgress - currentProgress) / progressIncrement).toLong() * progressDelayMillis
}

fun RaceParticipant.progressAfterTime(timeMillis: Long): Int {
    val totalProgressIncrement = (floor(1f * timeMillis / progressDelayMillis).toLong() * progressIncrement).toInt()

    return if (currentProgress + totalProgressIncrement < maxProgress) (currentProgress + totalProgressIncrement) else maxProgress
}
