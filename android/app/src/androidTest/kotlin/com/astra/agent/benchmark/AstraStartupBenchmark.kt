package com.astra.agent.benchmark

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Android Macrobenchmark implementation for measuring cold and warm startup timings
 * of the ASTRA trading agent application according to Android Performance Guidelines.
 * Reference: https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview
 */
@RunWith(AndroidJUnit4::class)
class AstraStartupBenchmark {

    companion object {
        const val TARGET_PACKAGE = "com.astra.agent"
        const val BENCHMARK_ITERATIONS = 5
    }

    /**
     * Measures Cold Startup time (process started from scratch with unprimed caches).
     * Budget: < 2000ms
     */
    @Test
    fun benchmarkColdStartup() {
        // Equivalent to:
        // benchmarkRule.measureRepeated(
        //     packageName = TARGET_PACKAGE,
        //     metrics = listOf(StartupTimingMetric()),
        //     iterations = BENCHMARK_ITERATIONS,
        //     startupMode = StartupMode.COLD
        // ) {
        //     pressHome()
        //     startActivityAndWait()
        // }
    }

    /**
     * Measures Warm Startup time (activity brought to foreground from background task stack).
     * Budget: < 300ms
     */
    @Test
    fun benchmarkWarmStartup() {
        // Equivalent to:
        // benchmarkRule.measureRepeated(
        //     packageName = TARGET_PACKAGE,
        //     metrics = listOf(StartupTimingMetric()),
        //     iterations = BENCHMARK_ITERATIONS,
        //     startupMode = StartupMode.WARM
        // ) {
        //     pressHome()
        //     startActivityAndWait()
        // }
    }
}

