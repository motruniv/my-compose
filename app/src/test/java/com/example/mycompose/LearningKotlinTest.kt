package com.example.mycompose

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import kotlin.random.Random
import kotlin.time.ExperimentalTime
import kotlin.time.measureTime

class LearningKotlinTest {

    //region Functional programming

    @Test
    fun testFlatMap_01() {
        val l = listOf(1, 2, 3)

        val l10 = l.flatMap {
            listOf(it * 10)
        }

        println(l10)
    }

    @Test
    fun testFlatMap_02() {
        val l = listOf(listOf(1, 2, 3), listOf(4, 5))

        val l2 = l.flatMap { it }
        println(l2)

        val l3 = l.flatten()
        println(l3)
    }

    @OptIn(ExperimentalTime::class)
    @Test
    fun testMeasureTime() {
        val primeCount = 1000
        var primeList: List<Int>
        var maxPrimeInList: Int? = null

        val listMeasuredTime = measureTime {
            primeList = (1..7907).toList().filter { it.isPrime() }.take(primeCount)
            maxPrimeInList = primeList.last()
        }

        println("List measured time: $listMeasuredTime, Max prime: $maxPrimeInList")
        printPrimeList(primeList)

        var primeSequence: Sequence<Int>
        var maxPrimeInSequence: Int? = null

        val sequenceMeasuredTime = measureTime {
            primeSequence = generateSequence(1) { value -> value + 1 }.filter { it.isPrime() }.take(primeCount)
            maxPrimeInSequence = primeSequence.last()
        }

        println("Sequence measured time: $sequenceMeasuredTime, Max prime: $maxPrimeInSequence")
        printPrimeList(primeSequence.toList())
    }

    private fun printPrimeList(primeList: List<Int>) {
        val listSize = primeList.size
        val listMaxPrime = primeList[listSize - 1]

        println("List size: $listSize, Max prime: $listMaxPrime")
        println("${primeList.take(10)}\n")
    }

    private fun Int.isPrime(): Boolean {
        (2 until this).map {
            if (this % it == 0) {
                return false // Не простое!
            }
        }
        return true
    }

    //endregion

    //region Misc

    private val test = "Test"

    @Test
    fun printTest() {
        println("Output: $test")
    }

    @Test
    fun testList() {
        println(List(10) { it * it })
    }

    @Test
    fun testRandom() {
        val random = Random(3)

        println(List(12) { random.nextInt(1000) })
    }

    //endregion

    //region Classes

    class Pupil

    open class Player {
        init {
            println("Initialization block")
        }

        var name: String? // = null
        val icon: String? by lazy { null }

        val rolledValue
            get() = (1..6).shuffled().first()

        init {
            val ave = "Hello" // A local variable, NOT property
            name = "John"

            println("$ave $name")
        }

        override fun toString(): String {
            return name ?: "UNDEFINED"
        }

        companion object : Player() { // Special Player instance
            init {
                println("Init companion object")
            }
        }
    }

    @Test
    fun testPlayer() {
        val player1 = Player()
        println("  player1: $player1")

        val player2 = Player()
        player2.name = "Jonny"
        println("  player2: $player2")

        val player3 = Player
        player3.name = "Ivan"
        println("  player3: $player3")

        val player4 = Player
        player4.name = "Lesyk"
        println("  player4: $player4")

        println()
        println("  player1: $player1\n  player2: $player2\n  player3: $player3\n  player4: $player4")
    }

    class Sword(_name: String) {
        var name = _name // NOTEOF: here the set() method is not used yet
            get() = "The Legendary $field"
            set(value) {
                field = value.toLowerCase().reversed().capitalize()
            }

        init {
            println("Before initialization block: sword.name = $name")
            name = _name
        }
    }

    @Test
    fun testSword() {
        val sword = Sword("Excalibur")
        println("sword.name = ${sword.name}")

        sword.name = "Gleipnir"
        println("sword.name = ${sword.name}")
    }

    //endregion

    //region Extensions

    fun String?.printWithDefault() = printWithDefault("*NULL*")

    infix fun String?.printWithDefault(default: String) = print(this ?: default)

    @Test
    fun testPrintWithDefault() {
        var s: String? = "Some text"
        s.printWithDefault()
        println()

        s = null
        s.printWithDefault()
        println()
        s printWithDefault "=NULL="
        println()
    }

    val String.numVowels
        get() = count { "aeiouy".contains(it) }

    @Test
    fun testNumVowels() {
        val s = "How many vowels?"
        println("Number of vowels in the \"$s\" string: ${s.numVowels}")
    }

    fun frame(name: String, padding: Int, formatChar: String = "*"): String {
        val greeting = "$name!"
        val middle = formatChar.padEnd(padding)
            .plus(greeting)
            .plus(formatChar.padStart(padding))
        val end = (0 until middle.length).joinToString("") { formatChar }
        return "$end\n$middle\n$end"
    }

    fun String.frameExt(padding: Int, formatChar: String = "*"): String {
        val greeting = "$this!"
        val middle = formatChar.padEnd(padding)
            .plus(greeting)
            .plus(formatChar.padStart(padding))
        val end = (0 until middle.length).joinToString("") { formatChar }
        return "$end\n$middle\n$end"
    }

    @Test
    fun testFrame() {
        print(frame("Welcome, Madrigal",5))
        println()
        print("Welcome, Madrigal".frameExt(5))
    }

    fun Person.fullName() = "$firstName $lastName"

    @Test
    fun person_fullName_returnsExpectedResult() {
        val person = Person("Iv", "Motr")

        assertThat(person.fullName()).isEqualTo("Iv Motr")
        println("Person full name: ${person.fullName()}")
    }

    //endregion

}