package com.android.example.cameraxbasic.views

import android.content.Context
import android.graphics.drawable.AnimatedImageDrawable
import android.os.Build
import android.util.AttributeSet
import android.util.Log
import android.widget.ImageView
import androidx.core.content.ContextCompat
import com.android.example.cameraxbasic.R
import com.android.example.cameraxbasic.config.AnimationConfig

/**
 * 简单可靠的WebP动画播放器
 * 使用定时器控制播放，确保只播放一次
 */
class SimpleWebPAnimationView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : ImageView(context, attrs, defStyleAttr) {

    companion object {
        private const val TAG = "SimpleWebPAnimation"
    }

    private var isAnimating = false
    
    // 停止动画的Runnable
    private val stopAnimationRunnable = Runnable {
        stopAnimationInternal()
    }

    init {
        visibility = GONE
        scaleType = ScaleType.CENTER_INSIDE
    }

    /**
     * 开始播放动画
     */
    fun startAnimation() {
        if (isAnimating) {
            Log.d(TAG, "动画正在播放，先停止")
            stopAnimation()
        }

        if (AnimationConfig.DEBUG_ANIMATION) {
            Log.d(TAG, "开始播放WebP动画，持续时间: ${AnimationConfig.WEBP_ANIMATION_DURATION}ms")
        }
        
        // 清除之前的回调
        removeCallbacks(stopAnimationRunnable)
        
        // 显示动画
        visibility = VISIBLE
        isAnimating = true
        
        // 加载并播放动画
        loadAndPlayAnimation()
        
        // 设置定时停止
        postDelayed(stopAnimationRunnable, AnimationConfig.WEBP_ANIMATION_DURATION)
    }
    
    private fun loadAndPlayAnimation() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                // 重新加载drawable以确保从头播放
                val drawable = ContextCompat.getDrawable(context, R.drawable.analyze)
                if (drawable is AnimatedImageDrawable) {
                    setImageDrawable(drawable)
                    drawable.start()
                    Log.d(TAG, "AnimatedImageDrawable开始播放")
                } else {
                    Log.w(TAG, "不是AnimatedImageDrawable类型")
                    setImageDrawable(drawable)
                }
            } else {
                // 低版本降级处理
                Log.w(TAG, "Android版本过低，显示静态图片")
                val drawable = ContextCompat.getDrawable(context, R.drawable.analyze)
                setImageDrawable(drawable)
            }
        } catch (e: Exception) {
            Log.e(TAG, "加载动画失败", e)
        }
    }

    /**
     * 停止播放动画
     */
    fun stopAnimation() {
        if (!isAnimating) return
        
        Log.d(TAG, "手动停止动画")
        removeCallbacks(stopAnimationRunnable)
        stopAnimationInternal()
    }
    
    /**
     * 内部停止动画方法
     */
    private fun stopAnimationInternal() {
        if (!isAnimating) return
        
        Log.d(TAG, "停止动画")
        isAnimating = false
        
        // 停止动画播放
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val drawable = drawable
            if (drawable is AnimatedImageDrawable) {
                drawable.stop()
            }
        }
        
        // 隐藏View
        visibility = GONE
    }

    /**
     * 检查是否正在播放动画
     */
    fun isPlaying(): Boolean = isAnimating

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        removeCallbacks(stopAnimationRunnable)
        stopAnimationInternal()
    }
}