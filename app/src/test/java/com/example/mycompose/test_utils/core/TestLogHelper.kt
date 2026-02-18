package com.example.mycompose.test_utils.core

import com.example.mycompose.UNIT_TEST_TAG
import org.slf4j.Logger
import org.slf4j.LoggerFactory

val testLogger: Logger = LoggerFactory.getLogger(UNIT_TEST_TAG)

fun prn(msg: Any?) {
    testLogger.info(msg?.toString())
}
