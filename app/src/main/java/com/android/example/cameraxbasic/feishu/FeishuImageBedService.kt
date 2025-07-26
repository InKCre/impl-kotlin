package com.android.example.cameraxbasic.feishu

import android.content.Context
import android.net.Uri
import android.util.Log
import com.android.example.cameraxbasic.config.FeishuConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

/**
 * 飞书图床上传服务
 * 用于将图片上传到飞书云盘作为图床
 */
class FeishuImageBedService(private val context: Context) {

    companion object {
        private const val TAG = "FeishuImageBed"
    }

    /**
     * 上传图片到飞书图床
     *
     * @param imageUri 图片URI
     * @return 成功时返回飞书文件 token，失败时返回 null
     */
    suspend fun uploadImage(imageUri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "开始上传图片到飞书: $imageUri")

            // 1. 获取飞书访问令牌
            val accessToken = FeishuSDK.getAccessToken(
                FeishuConfig.APP_ID,
                FeishuConfig.APP_SECRET
            )

            if (accessToken.startsWith("4") || accessToken.contains("错误") || accessToken.contains("失败")) {
                Log.e(TAG, "获取飞书访问令牌失败: $accessToken")
                return@withContext null
            }

            Log.d(TAG, "成功获取飞书访问令牌")

            // 2. 将 URI 转换为临时文件
            val tempFile = uriToTempFile(imageUri)
            if (tempFile == null) {
                Log.e(TAG, "无法创建临时文件")
                return@withContext null
            }

            try {
                // 3. 创建飞书 SDK 实例并上传文件
                val feishuSDK = FeishuSDK.create(accessToken)

                val fileName = generateFileName()
                Log.d(TAG, "开始上传文件: $fileName, 大小: ${tempFile.length()} bytes")

                val fileToken = feishuSDK.uploadMedia(
                    file = tempFile,
                    fileName = fileName,
                    parentNode = FeishuConfig.PARENT_NODE,
                    parentType = FeishuConfig.PARENT_TYPE
                )

                if (fileToken != "None" && !fileToken.contains(",") && !fileToken.contains("错误")) {
                    Log.i(TAG, "图片上传飞书成功，文件 token: $fileToken")

                    // 4. 可选：获取下载链接作为图床URL
                    val downloadUrl = feishuSDK.downloadMediaByLink(fileToken)
                    if (downloadUrl != "None" && !downloadUrl.contains(",")) {
                        Log.i(TAG, "获取飞书下载链接成功: $downloadUrl")
                        return@withContext downloadUrl
                    } else {
                        Log.w(TAG, "获取下载链接失败，返回文件 token: $fileToken")
                        // 即使获取下载链接失败，也返回文件 token
                        return@withContext "feishu://file_token/$fileToken"
                    }
                } else {
                    Log.e(TAG, "上传文件到飞书失败: $fileToken")
                    return@withContext null
                }

            } finally {
                // 清理临时文件
                if (tempFile.exists()) {
                    tempFile.delete()
                    Log.d(TAG, "已清理临时文件")
                }
            }

        } catch (e: Exception) {
            Log.e(TAG, "上传图片到飞书异常", e)
            return@withContext null
        }
    }

    /**
     * 将 URI 转换为临时文件
     */
    private suspend fun uriToTempFile(uri: Uri): File? = withContext(Dispatchers.IO) {
        try {
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: return@withContext null

            // 创建临时文件
            val tempFile = File.createTempFile("feishu_upload_", ".jpg", context.cacheDir)

            // 复制数据到临时文件
            inputStream.use { input ->
                FileOutputStream(tempFile).use { output ->
                    input.copyTo(output)
                }
            }

            Log.d(TAG, "创建临时文件成功: ${tempFile.absolutePath}, 大小: ${tempFile.length()}")
            return@withContext tempFile

        } catch (e: Exception) {
            Log.e(TAG, "创建临时文件失败", e)
            return@withContext null
        }
    }

    /**
     * 生成文件名
     */
    private fun generateFileName(): String {
        val timestamp = System.currentTimeMillis()
        return "camera_${timestamp}.jpg"
    }

    /**
     * 上传字节数组到飞书图床
     *
     * @param imageBytes 图片字节数组
     * @param fileName 文件名
     * @return 成功时返回飞书文件 token 或下载链接，失败时返回 null
     */
    suspend fun uploadImageBytes(imageBytes: ByteArray, fileName: String): String? = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "开始上传字节数组到飞书: $fileName, 大小: ${imageBytes.size} bytes")

            // 1. 获取飞书访问令牌
            val accessToken = FeishuSDK.getAccessToken(
                FeishuConfig.APP_ID,
                FeishuConfig.APP_SECRET
            )

            if (accessToken.startsWith("4") || accessToken.contains("错误") || accessToken.contains("失败")) {
                Log.e(TAG, "获取飞书访问令牌失败: $accessToken")
                return@withContext null
            }

            // 2. 创建飞书 SDK 实例并上传
            val feishuSDK = FeishuSDK.create(accessToken)

            val fileToken = feishuSDK.uploadMedia(
                fileBytes = imageBytes,
                fileName = fileName,
                parentNode = FeishuConfig.PARENT_NODE,
                parentType = FeishuConfig.PARENT_TYPE
            )

            if (fileToken != "None" && !fileToken.contains(",") && !fileToken.contains("错误")) {
                Log.i(TAG, "字节数组上传飞书成功，文件 token: $fileToken")

                // 获取下载链接
                val downloadUrl = feishuSDK.downloadMediaByLink(fileToken)
                if (downloadUrl != "None" && !downloadUrl.contains(",")) {
                    Log.i(TAG, "获取飞书下载链接成功: $downloadUrl")
                    return@withContext downloadUrl
                } else {
                    Log.w(TAG, "获取下载链接失败，返回文件 token: $fileToken")
                    return@withContext "feishu://file_token/$fileToken"
                }
            } else {
                Log.e(TAG, "上传字节数组到飞书失败: $fileToken")
                return@withContext null
            }

        } catch (e: Exception) {
            Log.e(TAG, "上传字节数组到飞书异常", e)
            return@withContext null
        }
    }
}
