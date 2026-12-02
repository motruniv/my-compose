package com.example.mycompose

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import com.example.mycompose.intro_coroutines.contributors.Variant
import com.example.mycompose.test_utils.core.prn
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Test

class QuickTest {

    @Test
    fun getFactorial() {
        val factorial3 = (1..3).sum()
        println("3! = $factorial3")
        println("4! = ${(1..4).sum()}")
        println("5! = ${(1..5).sum()}")
    }

    @Test
    fun testModifier() {
        val m1 = Modifier.alpha(0.1f)
        println("m1 = $m1")

        val m2 = m1.alpha(0.5f)
        println("m1 = $m1")
        println("m2 = $m2")
    }

    @Test
    fun getAllVariants() {
        val variants = Variant.entries.map { it.toString() }
        prn(variants)
    }

    @Test
    fun testPair() {
        val p = Pair(1, "One")
        val (n, s) = p
        prn("n = $n, s = $s")
    }

    @Test
    fun testThisLaunch() = runTest {
        launch {
            println("this in launch: $this")
            val thisInLaunch = this

            async {
                println("this in async: $this")
                println("this@launch in async: ${this@launch}")

                @Suppress("KotlinConstantConditions")
                assertThat(this@launch === thisInLaunch).isTrue()
            }.await()
        }
    }

    @Test
    fun testThisInMyFun() = runTest {
        "My string".myFun()
    }

    private suspend fun String.myFun() {
        println("length = $length")
        println("this in myFun: $this")
        val thisInMyFun = this

        coroutineScope {
            println("this in coroutineScope: $this")
            println("this@myFun in coroutineScope: ${this@myFun}")

            assertThat(this@myFun === thisInMyFun).isTrue()
        }
    }

    @Test
    fun testApply() {
        val list = mutableListOf(1, 2, 3)
        prn("Old list = $list")

        list.apply {
            add(4)
        }

        prn("New list = $list")
    }

    @Test
    fun testAlso() {
        val list = mutableListOf(1, 2, 3)
        prn("Old list = $list")

        list.also {
            it.add(4)
        }

        prn("New list = $list")
    }

    sealed class MySealedClass {
        sealed class MySealedSubClass : MySealedClass()

        object SubObject1 : MySealedClass()
        object SubObject2 : MySealedClass()
        object SubObject3 : MySealedSubClass()
    }

    @Test
    fun testSealedClass() {
        val obj: MySealedClass = MySealedClass.SubObject3

        val res = when(obj) {
            MySealedClass.SubObject1 -> 1
            MySealedClass.SubObject2 -> 2
            MySealedClass.SubObject3 -> 3
        }

        prn("res = $res")
    }
}