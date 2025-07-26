package com.android.example.cameraxbasic

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.example.cameraxbasic.utils.ImageUrlManager

/**
 * 显示所有图片URL的Activity（可选功能）
 */
class ImageUrlListActivity : AppCompatActivity() {
    
    private lateinit var imageUrlManager: ImageUrlManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        imageUrlManager = ImageUrlManager(this)
        
        // 创建简单的ListView显示URL
        val listView = ListView(this)
        setContentView(listView)
        
        // 获取所有URL
        val urls = imageUrlManager.getAllImageUrls()
        
        if (urls.isEmpty()) {
            Toast.makeText(this, "暂无图片URL", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        
        // 创建显示数据
        val displayData = urls.map { (url, date) ->
            "$date\n$url"
        }
        
        // 设置适配器
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, displayData)
        listView.adapter = adapter
        
        // 设置点击事件
        listView.setOnItemClickListener { _, _, position, _ ->
            val url = urls[position].first
            imageUrlManager.copyUrlToClipboard(url)
            Toast.makeText(this, "URL已复制到剪贴板", Toast.LENGTH_SHORT).show()
        }
        
        // 设置长按事件
        listView.setOnItemLongClickListener { _, _, position, _ ->
            val url = urls[position].first
            imageUrlManager.shareImageUrl(url)
            true
        }
        
        title = "图片URL列表 (${urls.size}张)"
    }
}