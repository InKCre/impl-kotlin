package com.android.example.cameraxbasic

import com.android.example.cameraxbasic.audio.MediaVolume
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class MediaVolumeTest {
    private var systemVolume = 5
    private val volume = MediaVolume({ systemVolume }, { systemVolume = it })

    @Test
    fun burstRestoresItsStartingLevelAndOnlyTheEchoIsIgnored() {
        for (level in listOf(6, 7)) {
            systemVolume = level
            assertTrue(volume.observeChange())
            assertFalse(volume.observeChange())
        }
        volume.restore()
        assertEquals(5, systemVolume)
        assertEquals(5, volume.current)
        assertFalse(volume.observeChange())

        // 不等待任何抑制窗口，下一次真实变化也应触发。
        systemVolume = 4
        assertTrue(volume.observeChange())
        volume.restore()
        assertEquals(5, systemVolume)
    }

    @Test
    fun restoreTimingDoesNotChangeWhichExternalAdjustmentsTriggerCapture() {
        // 0 表示不恢复，1 和 2 分别表示在第一次和第二次调节后执行回写。
        for (restoreAfter in 0..2) {
            systemVolume = 5
            val state = MediaVolume({ systemVolume }, { systemVolume = it })
            val captured = mutableListOf<Int>()
            for ((index, level) in listOf(6, 7, 4).withIndex()) {
                systemVolume = level
                if (state.observeChange()) captured.add(state.current)
                if (index + 1 == restoreAfter) {
                    state.restore()
                    if (state.observeChange()) captured.add(state.current)
                }
            }
            assertEquals(listOf(6, 7, 4), captured)
        }
    }

    @Test
    fun newerChangeBeforeTheTimerIsNotOverwritten() {
        systemVolume = 6
        assertTrue(volume.observeChange())
        systemVolume = 7
        volume.restore()
        assertEquals(7, systemVolume)
        assertTrue(volume.observeChange())
        volume.restore()
        assertEquals(5, systemVolume)
    }

    @Test
    fun returningToTheStartingLevelNeedsNoWrite() {
        val state = MediaVolume({ systemVolume }, { fail("无需写回") })
        systemVolume = 6
        assertTrue(state.observeChange())
        systemVolume = 5
        assertTrue(state.observeChange())
        state.restore()
    }

    @Test
    fun rejectedWriteDoesNotMaskTheNextChange() {
        val state = MediaVolume({ systemVolume }, { /* 系统忽略写入 */ })
        systemVolume = 6
        assertTrue(state.observeChange())
        state.restore()
        assertFalse(state.observeChange())
        systemVolume = 5
        assertTrue(state.observeChange())
    }

    @Test
    fun failedWriteEndsTheBurst() {
        val state = MediaVolume({ systemVolume }, {
            if (it == 5) throw SecurityException()
            systemVolume = it
        })
        systemVolume = 6
        assertTrue(state.observeChange())
        try {
            state.restore()
            fail("预期系统拒绝写入")
        } catch (_: SecurityException) {
            // 下一轮应以 6 为起点。
        }
        systemVolume = 7
        assertTrue(state.observeChange())
        state.restore()
        assertEquals(6, systemVolume)
    }

    @Test
    fun leavingTheViewCancelsPendingRestoration() {
        systemVolume = 6
        assertTrue(volume.observeChange())
        volume.cancelRestore()
        volume.restore()
        assertEquals(6, systemVolume)
    }
}
