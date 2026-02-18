package com.example.mycompose.test_utils.rules

import ch.qos.logback.classic.Level
import ch.qos.logback.classic.Logger
import com.example.mycompose.LOG_TAG

import org.junit.rules.TestWatcher
import org.junit.runner.Description
import org.slf4j.LoggerFactory

class LogLevelRule(
    private val loggerName: String = LOG_TAG,
    private val logLevel: Level = Level.ALL
) : TestWatcher() {

    private var currentLogLevel: Level? = null

    override fun starting(description: Description) {
        (LoggerFactory.getLogger(loggerName) as Logger).let { logger ->
            currentLogLevel = logger.level
            logger.level = logLevel
        }
    }

    override fun finished(description: Description) {
        (LoggerFactory.getLogger(loggerName) as Logger).let { logger ->
            logger.level = currentLogLevel
        }
    }
}