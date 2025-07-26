package com.android.example.cameraxbasic.utils

import android.widget.ScrollView
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.ConcurrentLinkedQueue

/**
 * 日志显示管理器
 * 用于在UI中显示实时日志信息
 */
class LogDisplayManager {
    private var logTextView: TextView? = null
    private var logScrollView: ScrollView? = null
    private val logQueue = ConcurrentLinkedQueue<String>()
    private val maxLogLines = 100 // 最大显示行数
    private val dateFormat = SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault())
    
    companion object {
        private const val TAG = "LogDisplayManager"
        
        // 单例实例
        @Volatile
        private var INSTANCE: LogDisplayManager? = null
        
        fun getInstance(): LogDisplayManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: LogDisplayManager().also { INSTANCE = it }
            }
        }
    }
    
    /**
     * 初始化日志显示组件
     */
    fun initialize(textView: TextView, scrollView: ScrollView) {
        this.logTextView = textView
        this.logScrollView = scrollView
        
        // 显示初始化信息
        addLog("INFO", "日志显示已初始化")
    }
    
    /**
     * 添加日志信息
     */
    fun addLog(level: String, message: String) {
        val timestamp = dateFormat.format(Date())
        val logEntry = "[$timestamp] $level: $message"
        
        logQueue.offer(logEntry)
        
        // 限制日志行数
        while (logQueue.size > maxLogLines) {
            logQueue.poll()
        }
        
        // 更新UI显示
        updateLogDisplay()
    }
    
    /**
     * 添加调试日志
     */
    fun debug(message: String) {
        addLog("DEBUG", message)
    }
    
    /**
     * 添加信息日志
     */
    fun info(message: String) {
        addLog("INFO", message)
    }
    
    /**
     * 添加警告日志
     */
    fun warn(message: String) {
        addLog("WARN", message)
    }
    
    /**
     * 添加错误日志
     */
    fun error(message: String) {
        addLog("ERROR", message)
    }
    
    /**
     * 添加成功日志
     */
    fun success(message: String) {
        addLog("SUCCESS", message)
    }
    
    /**
     * 更新日志显示
     */
    private fun updateLogDisplay() {
        logTextView?.post {
            val logText = logQueue.joinToString("\n")
            logTextView?.text = logText
            
            // 自动滚动到底部
            logScrollView?.post {
                logScrollView?.fullScroll(ScrollView.FOCUS_DOWN)
            }
        }
    }
    
    /**
     * 清空日志
     */
    fun clearLogs() {
        logQueue.clear()
        updateLogDisplay()
        addLog("INFO", "日志已清空")
    }
    
    /**
     * 获取所有日志文本
     */
    fun getAllLogs(): String {
        return logQueue.joinToString("\n")
    }
    
    /**
     * 释放资源
     */
    fun release() {
        logTextView = null
        logScrollView = null
    }
}