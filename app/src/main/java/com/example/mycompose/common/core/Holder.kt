package com.example.mycompose.common.core

import kotlin.reflect.KProperty

class Holder<T>(var value: T)

operator fun <T> Holder<T>.getValue(thisRef: Any?, property: KProperty<*>): T {
    return value
}

operator fun <T> Holder<T>.setValue(thisRef: Any?, property: KProperty<*>, newValue: T) {
    value = newValue
}