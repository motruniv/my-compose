package com.example.mycompose.utils

import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import org.joda.time.format.DateTimeFormat
import org.joda.time.format.DateTimeFormatter
import java.util.*

val INTERNATIONAL_TIME_FORMATTER: DateTimeFormatter = DateTimeFormat.forPattern("HH:mm:ss")
val INTERNATIONAL_TIME_FORMATTER_MILLIS: DateTimeFormatter = DateTimeFormat.forPattern("HH:mm:ss.SSS")

object DateTimeUtils {

    fun timeToString(dateTime: DateTime?): String {
        return dateTimeToString(dateTime, INTERNATIONAL_TIME_FORMATTER.withZone(getCurrentTimeZone()))
    }

    fun dateTimeToString(dateTime: DateTime?, formatter: DateTimeFormatter?): String {
        return dateTime?.toString(formatter) ?: ""
    }

    fun getCurrentTimeZone(): DateTimeZone? {
        return DateTimeZone.forTimeZone(TimeZone.getDefault())
    }

}