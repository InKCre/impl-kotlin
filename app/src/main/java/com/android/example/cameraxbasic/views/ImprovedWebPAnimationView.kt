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
import java.lang.ref.WeakReference

/**
 * 改进的WebP动画播放器
 * 解决重复播放和不从头播放的问题
 */
class ImprovedWebPAnimationView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : ImageView(context, attrs, defStyleAttr) {

    companion object {
        private const val TAG = "ImprovedWebPAnimation"
    }

    private var animationDrawable: AnimatedImageDrawable? = null
    private var isAnimating = false
    private var animationCallback: AnimationEndCallback? = null
    
    // 使用弱引用避免内存泄漏
    private class AnimationEndCallback(view: ImprovedWebPAnimationView) : 
        android.graphics.drawable.Animatable2.AnimationCallback() {
        
        private val viewRef = WeakReference(view)
        
        override fun onAnimationEnd(drawable: Drawable?) {
            viewRef.get()?.let { view ->
                view.post {
                    Log.d(TAG, "动画播放完成回调")
                    view.onAnimationCompleted()
                }
            }
        }
    }

    init {
        visibility = GONE
        scaleType = ScaleType.CENTER_INSIDE
        loadWebPAnimation()
    }

    private fun loadWebPAnimation() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val drawable = ContextCompat.getDrawable(context, R.drawable.analyze)
                if (drawable is AnimatedImageDrawable) {
                    animationDrawable = drawable
                    
                    // 创建并注册动画回调
                    animationCallback = AnimationEndCallback(this)
                    drawable.registerAnimationCallback(animationCallback!!)
                    
                    setImageDrawable(drawable)
                    Log.d(TAG, "WebP动画加载成功")
                } else {
                    Log.w(TAG, "不是AnimatedImageDrawable类型")
                    setImageDrawable(drawable)
                }
            } else {
                Log.w(TAG, "Android版本过低，不支持WebP动画")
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
            Log.d(TAG, "动画正在播放，先停止")
            forceStopAnimation()
        }

        visibility = VISIBLE
        isAnimating = true

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && animationDrawable != null) {
            animationDrawable?.let { drawable ->
                Log.d(TAG, "开始播放WebP动画")
                
                // 重新创建drawable实例以确保从头播放
                reloadAnimation()
                
                // 开始播放
                animationDrawable?.start()
                
                // 设置固定时长的超时停止，确保动画只播放一次
                // 根据你的WebP动画实际时长调整这个值
                postDelayed(timeoutStopRunnable, 3000) // 3秒后强制停止
            }
        } else {
            // 降级处理
            Log.d(TAG, "降级播放静态图片")
            postDelayed({
                onAnimationCompleted()
            }, 2000)
        }
    }
    
    /**
     * 重新加载动画以确保从头播放
     */
    private fun reloadAnimation() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                // 停止当前动画
                animationDrawable?.stop()
                
                // 重新创建drawable
                val newDrawable = ContextCompat.getDrawable(context, R.drawable.analyze)
                if (newDrawable is AnimatedImageDrawable) {
                    // 注销旧的回调
                    animationCallback?.let { callback ->
                        animationDrawable?.unregisterAnimationCallback(callback)
                    }
                    
                    // 设置新的drawable
                    animationDrawable = newDrawable
                    
                    // 注册新的回调
                    animationCallback = AnimationEndCallback(this)
                    newDrawable.registerAnimationCallback(animationCallback!!)
                    
                    setImageDrawable(newDrawable)
                    Log.d(TAG, "重新加载动画成功")
                }
            } catch (e: Exception) {
                Log.e(TAG, "重新加载动画失败", e)
            }
        }
    }

    /**
     * 动画播放完成回调
     */
    private fun onAnimationCompleted() {
        Log.d(TAG, "动画播放完成")
        stopAnimation()
    }

    /**
     * 停止播放动画
     */
    fun stopAnimation() {
        if (!isAnimating) return
        
        Log.d(TAG, "停止动画")
        forceStopAnimation()
    }
    
    // 超时停止的Runnable
    private val timeoutStopRunnable = Runnable {
        Log.d(TAG, "超时停止动画")
        onAnimationCompleted()
    }

    /**
     * 强制停止动画
     */
    private fun forceStopAnimation() {
        isAnimating = false
        visibility = GONE
        
        // 移除超时回调
        removeCallbacks(timeoutStopRunnable)
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            animationDrawable?.stop()
        }
        
        Log.d(TAG, "强制停止动画完成")
    }

    /**
     * 检查是否正在播放动画
     */
    fun isPlaying(): Boolean = isAnimating

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        
        // 清理资源
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            animationCallback?.let { callback ->
                animationDrawable?.unregisterAnimationCallback(callback)
            }
        }
        
        forceStopAnimation()
        animationCallback = null
    }
    
    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        // 重新加载动画
        loadWebPAnimation()
    }
}