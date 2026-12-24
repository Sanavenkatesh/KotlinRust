package com.sanavenkat.kotlinrust

object NativeCalculator {

    init {
        System.loadLibrary("calculator")
    }

    external fun add(a: Double, b: Double): Double

    external fun subtract(a: Double, b: Double): Double
}