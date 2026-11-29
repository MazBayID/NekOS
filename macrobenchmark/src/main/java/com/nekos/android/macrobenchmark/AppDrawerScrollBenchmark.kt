package com.nekos.android.macrobenchmark

import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@LargeTest
@RunWith(AndroidJUnit4::class)
class AppDrawerScrollBenchmark {
    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()

    @Test
    fun scrollAppDrawer() = benchmarkRule.measureRepeated(
        packageName = "com.nekos.android",
        metrics = listOf(FrameTimingMetric()),
        iterations = 5,
        startupMode = StartupMode.WARM,
        setupBlock = {
            pressHome()
            startActivityAndWait()

            val centerX = device.displayWidth / 2
            val startY = (device.displayHeight * 0.86f).toInt()
            val endY = (device.displayHeight * 0.22f).toInt()
            var drawerOpened = false
            repeat(10) {
                if (!drawerOpened) {
                    device.swipe(centerX, startY, centerX, endY, 24)
                    drawerOpened = device.wait(
                        Until.hasObject(By.text("Applications")),
                        1_500
                    )
                }
            }

            check(drawerOpened) {
                "App Drawer did not open. Ensure NekOS Home is fully loaded before running the benchmark."
            }
            check(device.wait(Until.hasObject(By.res("app_drawer_grid")), 5_000)) {
                "App Drawer grid benchmark tag was not found."
            }
        }
    ) {
        val appGrid = device.findObject(By.res("app_drawer_grid"))
        appGrid.setGestureMargin(device.displayWidth / 8)

        repeat(2) {
            appGrid.fling(Direction.UP)
            appGrid.fling(Direction.DOWN)
        }
    }
}
