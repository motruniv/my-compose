package com.example.mycompose.common.core

import com.example.mycompose.LOG_TAG
import org.slf4j.Logger
import org.slf4j.LoggerFactory

// val log: Logger = LoggerFactory.getLogger(AppMainActivity::class.java)
val log: Logger = LoggerFactory.getLogger(LOG_TAG)

fun logt(msg: String?) {
    log.trace(msg)
}

fun logd(msg: String?) {
    log.debug(msg)
}

fun log(msg: String?) {
    log.info(msg)
}

fun loge(msg: String?) {
    log.error(msg)
}
