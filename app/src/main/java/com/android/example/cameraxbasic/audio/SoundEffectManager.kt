package com.android.example.cameraxbasic.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import android.util.Log
import com.android.example.cameraxbasic.R
import com.android.example.cameraxbasic.config.AnimationConfig

/**
 * 音效管理器
 */
class SoundEffectManager(private val context: Context) {
    
    companion object {
        private const val TAG = "SoundEffectManager"
    }
    
    private var soundPool: SoundPool? = null
    private var captureSoundId: Int = -1
    private var isInitialized = false
    
    init {
        initializeSoundPool()
    }
    
    private fun initializeSoundPool() {
        try {
            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            
            soundPool = SoundPool.Builder()
                .setMaxStreams(3)
                .setAudioAttributes(audioAttributes)
                .build()
            
            soundPool?.let { pool ->
                captureSoundId = pool.load(context, R.raw.analyze_sfx, 1) // 现在使用OGG格式
                
                pool.setOnLoadCompleteListener { _, sampleId, status ->
                    isInitialized = (status == 0)
                    if (AnimationConfig.DEBUG_ANIMATION) {
                        Log.d(TAG, "音效加载: sampleId=$sampleId, status=$status")
                    }
                }
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "初始化失败", e)
        }
    }
    
    fun playCaptureSound() {
        if (!isInitialized || captureSoundId == -1) {
            return
        }
        
        try {
            soundPool?.let { pool ->
                val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                val currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                val volume = if (maxVolume > 0) currentVolume.toFloat() / maxVolume.toFloat() else 0.5f
                
                pool.play(captureSoundId, volume, volume, 1, 0, 1.0f)
                
                if (AnimationConfig.DEBUG_ANIMATION) {
                    Log.d(TAG, "播放音效: volume=$volume")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "播放失败", e)
        }
    }
    
    fun release() {
        try {
            soundPool?.release()
            soundPool = null
            isInitialized = false
        } catch (e: Exception) {
            Log.e(TAG, "释放失败", e)
        }
    }
}