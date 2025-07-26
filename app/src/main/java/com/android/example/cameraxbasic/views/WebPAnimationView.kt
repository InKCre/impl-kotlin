package com.android.example.cameraxbasic.views

import android.content.Context
import android.graphics.drawable.AnimatedImageDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.AttributeSet
import android.util.Log
import android.widget.ImageView
import androidx.core.content.ContextCompat
import com.android.example.cameraxbasic.R

/**
 * WebP动画播放器
 */
class WebPAnimationView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : ImageView(context, attrs, defStyleAttr) {

    companion object {
        private const val TAG = "WebPAnimationView"
    }

    private var animationDrawable: AnimatedImageDrawable? = null
    private var isAnimating = false

    init {
        // 初始时隐藏
        visibility = GONE
        scaleType = ScaleType.CENTER_INSIDE
        
        // 加载WebP动画
        loadWebPAnimation()
    }

    private fun loadWebPAnimation() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                // Android P (API 28) 及以上支持AnimatedImageDrawable
                val drawable = ContextCompat.getDrawable(context, R.drawable.analyze)
                if (drawable is AnimatedImageDrawable) {
                    animationDrawable = drawable
                    
                    // 设置动画回调
                    drawable.registerAnimationCallback(object : android.graphics.drawable.Animatable2.AnimationCallback() {
                        override fun onAnimationEnd(drawable: android.graphics.drawable.Drawable?) {
                            post {
                                Log.d(TAG, "WebP动画播放完成")
                                stopAnimation()
                            }
                        }
                    })
                    
                    setImageDrawable(drawable)
                    Log.d(TAG, "WebP动画加载成功")
                } else {
                    Log.w(TAG, "不是AnimatedImageDrawable类型")
                    // 降级处理：作为静态图片显示
                    setImageDrawable(drawable)
                }
            } else {
                // 低版本Android，作为静态图片处理
                Log.w(TAG, "Android版本过低，不支持WebP动画，将作为静态图片显示")
                val drawable = ContextCompat.getDrawable(context, R.drawable.analyze)
                setImageDrawable(drawable)
            }
        } catch (e: Exception) {
            Log.e(TAG, "加载WebP动画失败", e)
        }
    }

    /**
     * 开始播放动画
     */
    fun startAnimation() {
        if (isAnimating) {
            Log.d(TAG, "动画已在播放中，先停止当前动画")
            stopAnimation()
        }

        visibility = VISIBLE
        isAnimating = true

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && animationDrawable != null) {
            // 使用AnimatedImageDrawable播放
            animationDrawable?.let { drawable ->
                // 确保动画停止
                drawable.stop()
                
                // 清除之前的回调
                removeCallbacks(stopAnimationRunnable)
                
                // 开始播放（AnimationCallback会自动处理结束）
                drawable.start()
                
                Log.d(TAG, "开始播放WebP动画")
                
                // 设置备用超时，防止回调失效
                val duration = estimateAnimationDuration()
                postDelayed(stopAnimationRunnable, duration + 500) // 多500ms作为缓冲
            }
        } else {
            // 降级处理：显示静态图片一段时间
            Log.d(TAG, "播放静态图片")
            removeCallbacks(stopAnimationRunnable)
            postDelayed(stopAnimationRunnable, 1500) // 显示1.5秒
        }
    }

    // 停止动画的Runnable，避免重复创建
    private val stopAnimationRunnable = Runnable {
        stopAnimation()
    }

    /**
     * 停止播放动画
     */
    fun stopAnimation() {
        if (!isAnimating) return

        // 清除所有待执行的回调
        removeCallbacks(stopAnimationRunnable)
        
        isAnimating = false
        visibility = GONE

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && animationDrawable != null) {
            animationDrawable?.stop()
        }

        Log.d(TAG, "停止WebP动画")
    }

    /**
     * 估算动画持续时间
     */
    private fun estimateAnimationDuration(): Long {
        // 由于WebP动画的持续时间难以直接获取，我们使用一个合理的默认值
        // 你可以根据实际动画长度调整这个值
        return 2000L // 2秒
    }

    /**
     * 检查是否正在播放动画
     */
    fun isPlaying(): Boolean {
        return isAnimating
    }

    /**
     * 设置动画播放完成回调
     */
    fun setOnAnimationEndListener(listener: () -> Unit) {
        if (isAnimating) {
            val duration = estimateAnimationDuration()
            postDelayed(listener, duration)
        } else {
            listener()
        }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        // 清除所有回调并停止动画
        removeCallbacks(stopAnimationRunnable)
        stopAnimation()
    }
    
    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        // 重新加载动画以确保状态正确
        loadWebPAnimation()
    }
}