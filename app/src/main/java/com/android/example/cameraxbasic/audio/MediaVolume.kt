package com.android.example.cameraxbasic.audio

/** 主线程上的媒体音量读数，一次连续调节只记住起点。 */
internal class MediaVolume(
    private val read: () -> Int,
    private val write: (Int) -> Unit
) {
    var current = read()
        private set

    private var original: Int? = null

    fun observeChange(): Boolean {
        val volume = read()
        if (volume == current) return false
        if (original == null) original = current
        current = volume
        return true
    }

    fun restore() {
        val target = original ?: return
        // 最新调节可能已生效，但对应广播还在主线程队列中。
        if (read() != current) return
        original = null
        if (target == current) return

        write(target)
        // 只认已确认的回写。系统拒写或另一调节抢先时，不吞掉下一次变化。
        if (read() == target) current = target
    }

    fun cancelRestore() {
        original = null
    }
}
