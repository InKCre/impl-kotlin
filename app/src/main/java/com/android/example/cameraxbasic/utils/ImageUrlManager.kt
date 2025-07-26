package com.android.example.cameraxbasic.utils

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.util.Log
import java.text.SimpleDateFormat
import java.util.*

/**
 * 图片URL管理工具类
 */
class ImageUrlManager(private val context: Context) {
    
    companion object {
        private const val TAG = "ImageUrlManager"
        private const val PREFS_NAME = "camera_image_urls"
        private const val KEY_LATEST_URL = "latest_url"
        private const val KEY_URL_COUNT = "url_count"
    }
    
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    
    /**
     * 保存图片URL
     */
    fun saveImageUrl(url: String) {
        val timestamp = System.currentTimeMillis()
        val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(timestamp))
        
        prefs.edit().apply {
            // 保存最新的URL
            putString(KEY_LATEST_URL, url)
            
            // 保存带时间戳的URL
            putString("url_$timestamp", url)
            putString("date_$timestamp", dateStr)
            
            // 更新URL计数
            val count = prefs.getInt(KEY_URL_COUNT, 0)
            putInt(KEY_URL_COUNT, count + 1)
            
            apply()
        }
        
        Log.d(TAG, "已保存图片URL: $url")
    }
    
    /**
     * 获取最新的图片URL
     */
    fun getLatestImageUrl(): String? {
        return prefs.getString(KEY_LATEST_URL, null)
    }
    
    /**
     * 获取所有保存的图片URL
     */
    fun getAllImageUrls(): List<Pair<String, String>> {
        val urls = mutableListOf<Pair<String, String>>()
        val allPrefs = prefs.all
        
        for ((key, value) in allPrefs) {
            if (key.startsWith("url_")) {
                val timestamp = key.removePrefix("url_")
                val dateKey = "date_$timestamp"
                val date = prefs.getString(dateKey, "未知时间")
                urls.add(Pair(value as String, date ?: "未知时间"))
            }
        }
        
        return urls.sortedByDescending { it.second }
    }
    
    /**
     * 复制URL到剪贴板
     */
    fun copyUrlToClipboard(url: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("图片URL", url)
        clipboard.setPrimaryClip(clip)
        Log.d(TAG, "URL已复制到剪贴板: $url")
    }
    
    /**
     * 分享图片URL
     */
    fun shareImageUrl(url: String) {
        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "图片链接: $url")
            putExtra(Intent.EXTRA_SUBJECT, "分享图片")
        }
        
        val chooser = Intent.createChooser(shareIntent, "分享图片URL")
        if (chooser.resolveActivity(context.packageManager) != null) {
            context.startActivity(chooser)
        }
    }
    
    /**
     * 清除所有保存的URL
     */
    fun clearAllUrls() {
        prefs.edit().clear().apply()
        Log.d(TAG, "已清除所有保存的URL")
    }
    
    /**
     * 获取URL总数
     */
    fun getUrlCount(): Int {
        return prefs.getInt(KEY_URL_COUNT, 0)
    }
    
    /**
     * 验证URL是否可访问
     */
    fun isUrlValid(url: String): Boolean {
        return url.startsWith("http://") || url.startsWith("https://")
    }
    
    /**
     * 从URL提取文件名
     */
    fun getFileNameFromUrl(url: String): String {
        return url.substringAfterLast("/")
    }
    
    /**
     * 生成缩略图URL（如果OSS支持图片处理）
     */
    fun getThumbnailUrl(originalUrl: String, width: Int = 200, height: Int = 200): String {
        // 阿里云OSS图片处理参数示例
        return "$originalUrl?x-oss-process=image/resize,w_$width,h_$height"
    }
}