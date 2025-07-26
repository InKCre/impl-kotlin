package com.android.example.cameraxbasic.config

/**
 * 动画配置类
 */
object AnimationConfig {
    
    /**
     * WebP动画持续时间（毫秒）
     * 请根据你的analyze.webp文件的实际播放时长来调整这个值
     * 
     * 如何确定正确的时长：
     * 1. 在视频编辑软件中查看WebP文件的时长
     * 2. 或者先设置一个较大的值（如5000），观察动画实际播放时长
     * 3. 然后调整为实际时长 + 200-500ms的缓冲时间
     */
    const val WEBP_ANIMATION_DURATION = 1500L // 2.5秒，请根据实际情况调整
    
    /**
     * 是否启用调试日志
     */
    const val DEBUG_ANIMATION = true
    
    /**
     * 是否启用拍摄音效
     */
    const val ENABLE_CAPTURE_SOUND = true
    
    /**
     * 音效音量 (0.0 - 1.0)
     * 实际播放音量 = 系统音量 * 此设置
     */
    const val SOUND_VOLUME = 1.0f
    
    /**
     * 是否启用音量恢复功能
     * true: 音量键拍摄后自动恢复到原音量
     * false: 保持音量键调整后的音量
     */
    const val ENABLE_VOLUME_RESTORE = true
    
    /**
     * 音量恢复延迟时间（毫秒）
     * 拍摄后多长时间恢复音量
     */
    const val VOLUME_RESTORE_DELAY = 1000L
}