package com.android.example.cameraxbasic.http

import android.content.Context
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream

/**
 * HTTP图床上传服务
 * 使用普通HTTP请求进行图片上传和下载，无需认证
 */
class HttpImageBedService(
    private val context: Context,
    private val baseUrl: String = HttpImageBedConfig.BASE_URL
) {

    companion object {
        private const val TAG = "HttpImageBed"
    }

    private val client = OkHttpClient.Builder().build()

    /**
     * 上传图片到HTTP图床
     *
     * @param imageUri 图片URI
     * @return 成功时返回图片下载URL，失败时返回null
     */
    suspend fun uploadImage(imageUri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "开始上传图片到HTTP图床: $imageUri")

            // 1. 将URI转换为临时文件
            val tempFile = uriToTempFile(imageUri)
            if (tempFile == null) {
                Log.e(TAG, "无法创建临时文件")
                return@withContext null
            }

            try {
                // 2. 生成文件名
                val fileName = generateFileName()
                Log.d(TAG, "开始上传文件: $fileName, 大小: ${tempFile.length()} bytes")

                // 3. 构建multipart请求
                val requestBody = MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart(
                        "file",
                        fileName,
                        tempFile.asRequestBody("image/jpeg".toMediaType())
                    )
                    .build()

                val request = Request.Builder()
                    .url("$baseUrl/upload")
                    .post(requestBody)
                    .build()

                // 4. 发送请求
                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        val responseBody = response.body?.string()
                        Log.i(TAG, "图片上传成功，响应: $responseBody")

                        // 构建下载URL
                        val downloadUrl = "$baseUrl/download/$fileName"
                        Log.i(TAG, "图片下载URL: $downloadUrl")
                        return@withContext downloadUrl
                    } else {
                        Log.e(TAG, "上传失败: ${response.code}, ${response.body?.string()}")
                        return@withContext null
                    }
                }

            } finally {
                // 清理临时文件
                if (tempFile.exists()) {
                    tempFile.delete()
                    Log.d(TAG, "已清理临时文件")
                }
            }

        } catch (e: Exception) {
            Log.e(TAG, "上传图片异常", e)
            return@withContext null
        }
    }

    /**
     * 上传字节数组到HTTP图床
     *
     * @param imageBytes 图片字节数组
     * @param fileName 文件名
     * @return 成功时返回图片下载URL，失败时返回null
     */
    suspend fun uploadImageBytes(imageBytes: ByteArray, fileName: String): String? = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "开始上传字节数组到HTTP图床: $fileName, 大小: ${imageBytes.size} bytes")

            // 构建multipart请求
            val requestBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart(
                    "file",
                    fileName,
                    imageBytes.toRequestBody("image/jpeg".toMediaType())
                )
                .build()

            val request = Request.Builder()
                .url("$baseUrl/upload")
                .post(requestBody)
                .build()

            // 发送请求
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val responseBody = response.body?.string()
                    Log.i(TAG, "字节数组上传成功，响应: $responseBody")

                    // 构建下载URL
                    val downloadUrl = "$baseUrl/download/$fileName"
                    Log.i(TAG, "图片下载URL: $downloadUrl")
                    return@withContext downloadUrl
                } else {
                    Log.e(TAG, "上传字节数组失败: ${response.code}, ${response.body?.string()}")
                    return@withContext null
                }
            }

        } catch (e: Exception) {
            Log.e(TAG, "上传字节数组异常", e)
            return@withContext null
        }
    }

    /**
     * 将URI转换为临时文件
     */
    private suspend fun uriToTempFile(uri: Uri): File? = withContext(Dispatchers.IO) {
        try {
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: return@withContext null

            // 创建临时文件
            val tempFile = File.createTempFile("http_upload_", ".jpg", context.cacheDir)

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
     * 测试图床连接性
     */
    suspend fun testConnection(): Boolean = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url(baseUrl)
                .head()
                .build()

            client.newCall(request).execute().use { response ->
                val isConnected = response.isSuccessful
                Log.d(TAG, "连接测试结果: $isConnected")
                return@withContext isConnected
            }
        } catch (e: Exception) {
            Log.e(TAG, "连接测试失败", e)
            return@withContext false
        }
    }
}
