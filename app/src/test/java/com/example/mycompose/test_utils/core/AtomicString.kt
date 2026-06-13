package com.example.mycompose.test_utils.core

import java.util.concurrent.atomic.AtomicReference

class AtomicString(initialValue: String = "") {

    private val ref = AtomicReference(initialValue)

   fun get(): String = ref.get()
   fun set(newValue: String) = ref.set(newValue)

    fun compareAndSet(expect: String, update: String): Boolean {
        return ref.compareAndSet(expect, update)
    }

    fun updateAndGet(transform: (String) -> String): String {
        return ref.updateAndGet(transform)
    }
}