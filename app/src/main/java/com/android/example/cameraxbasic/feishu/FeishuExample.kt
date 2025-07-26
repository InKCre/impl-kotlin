package com.android.example.cameraxbasic.feishu

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * 飞书 SDK 使用示例
 */
class FeishuExample {

    // 应用配置信息
    private val appId = "your_app_id"
    private val appSecret = "your_app_secret"

    /**
     * 完整的上传媒体文件示例
     */
    fun uploadMediaExample(file: File, parentNode: String) {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                // 1. 获取访问令牌
                val accessToken = FeishuSDK.getAccessToken(appId, appSecret)

                if (accessToken.startsWith("4") || accessToken.contains("错误")) {
                    println("获取访问令牌失败: $accessToken")
                    return@launch
                }

                // 2. 创建 SDK 实例
                val feishuSDK = FeishuSDK.create(accessToken)

                // 3. 上传文件
                val fileToken = feishuSDK.uploadMedia(
                    file = file,
                    fileName = file.name,
                    parentNode = parentNode,
                    parentType = "bitable_file"
                )

                if (fileToken != "None" && !fileToken.contains(",")) {
                    println("文件上传成功，文件 token: $fileToken")

                    // 4. 可选：获取下载链接
                    val downloadUrl = feishuSDK.downloadMediaByLink(fileToken)
                    println("下载链接: $downloadUrl")
                } else {
                    println("文件上传失败: $fileToken")
                }

            } catch (e: Exception) {
                println("上传过程中发生错误: ${e.message}")
            }
        }
    }

    /**
     * 上传字节数组示例
     */
    fun uploadBytesExample(fileBytes: ByteArray, fileName: String, parentNode: String) {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                // 获取访问令牌
                val accessToken = FeishuSDK.getAccessToken(appId, appSecret)

                if (accessToken.startsWith("4") || accessToken.contains("错误")) {
                    println("获取访问令牌失败: $accessToken")
                    return@launch
                }

                // 创建 SDK 实例并上传
                val feishuSDK = FeishuSDK.create(accessToken)
                val fileToken = feishuSDK.uploadMedia(
                    fileBytes = fileBytes,
                    fileName = fileName,
                    parentNode = parentNode,
                    parentType = "bitable_file"
                )

                if (fileToken != "None" && !fileToken.contains(",")) {
                    println("字节数组上传成功，文件 token: $fileToken")
                } else {
                    println("字节数组上传失败: $fileToken")
                }

            } catch (e: Exception) {
                println("上传过程中发生错误: ${e.message}")
            }
        }
    }

    /**
     * 在 Activity 或 Fragment 中使用的示例
     */
    suspend fun uploadInActivity(file: File, parentNode: String): String? {
        return withContext(Dispatchers.IO) {
            try {
                // 获取访问令牌
                val accessToken = FeishuSDK.getAccessToken(appId, appSecret)

                if (accessToken.startsWith("4") || accessToken.contains("错误")) {
                    return@withContext null
                }

                // 上传文件
                val feishuSDK = FeishuSDK.create(accessToken)
                val fileToken = feishuSDK.uploadMedia(
                    file = file,
                    fileName = file.name,
                    parentNode = parentNode
                )

                if (fileToken != "None" && !fileToken.contains(",")) {
                    fileToken
                } else {
                    null
                }
            } catch (e: Exception) {
                null
            }
        }
    }
}

/**
 * 在 Activity 中的使用示例
 */
/*
class MainActivity : AppCompatActivity() {

    private val feishuExample = FeishuExample()

    private fun uploadPhoto(photoFile: File) {
        lifecycleScope.launch {
            val fileToken = feishuExample.uploadInActivity(
                file = photoFile,
                parentNode = "your_parent_node_token"
            )

            if (fileToken != null) {
                // 上传成功，处理文件 token
                Toast.makeText(this@MainActivity, "上传成功: $fileToken", Toast.LENGTH_SHORT).show()
            } else {
                // 上传失败
                Toast.makeText(this@MainActivity, "上传失败", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
*/
