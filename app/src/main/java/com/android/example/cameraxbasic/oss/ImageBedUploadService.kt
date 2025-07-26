package com.android.example.cameraxbasic.oss

import android.content.Context
import android.net.Uri
import android.util.Base64
import android.util.Log
import com.android.example.cameraxbasic.utils.LogDisplayManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * 图床上传服务 - 基于阿里云OSS表单上传
 * 参考TS实现的Kotlin版本
 */
class ImageBedUploadService(private val context: Context) {
    private val stsService = STSService()
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()
    
    companion object {
        private const val TAG = "ImageBedUploadService"
    }
    
    /**
     * 上传图片到OSS图床
     * @param imageUri 图片URI
     * @return 上传成功返回图片URL，失败返回null
     */
    suspend fun uploadImage(imageUri: Uri): String? = withContext(Dispatchers.IO) {
        val logManager = LogDisplayManager.getInstance()
        var tempFile: File? = null
        
        try {
            logManager.info("开始图床上传...")
            
            // 1. 获取STS凭证
            val stsResult = stsService.getSTS()
            if (stsResult.isFailure) {
                logManager.error("获取STS凭证失败")
                return@withContext null
            }
            
            val credentials = stsResult.getOrNull() ?: return@withContext null
            logManager.success("STS凭证获取成功")
            
            // 2. 生成文件名和对象键
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.getDefault()).format(Date())
            val objectKey = "${OSSConfig.UPLOAD_FOLDER}photo_$timestamp.jpg"
            logManager.debug("对象键: $objectKey")
            
            // 3. 创建临时文件
            tempFile = createTempFileFromUri(imageUri)
            if (tempFile == null) {
                logManager.error("创建临时文件失败")
                return@withContext null
            }
            
            logManager.debug("文件大小: ${tempFile.length() / 1024}KB")
            
            // 4. 生成签名
            val signatureData = generateSignature(credentials, objectKey)
            logManager.debug("签名生成成功")
            
            // 5. 构建表单上传请求
            val requestBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("key", objectKey)
                .addFormDataPart("signature", signatureData.signature)
                .addFormDataPart("OSSAccessKeyId", credentials.AccessKeyId)
                .addFormDataPart("x-oss-security-token", credentials.SecurityToken)
                .addFormDataPart("x-oss-object-acl", "public-read")
                .addFormDataPart("policy", signatureData.policy)
                .addFormDataPart(
                    "file", 
                    tempFile.name,
                    tempFile.asRequestBody("image/jpeg".toMediaType())
                )
                .build()
            
            // 6. 执行上传
            val request = Request.Builder()
                .url(OSSConfig.OSS_UPLOAD_URL)
                .post(requestBody)
                .build()
            
            logManager.info("开始执行上传...")
            
            val response = client.newCall(request).execute()
            
            logManager.debug("上传响应状态码: ${response.code}")
            
            if (response.code == 204) {
                // 上传成功，构建访问URL
                val imageUrl = "${OSSConfig.OSS_UPLOAD_URL}/$objectKey"
                logManager.success("图片上传成功!")
                logManager.info("图片URL: $imageUrl")
                return@withContext imageUrl
            } else {
                val errorBody = response.body?.string()
                logManager.error("上传失败，状态码: ${response.code}")
                logManager.error("错误信息: $errorBody")
                return@withContext null
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "上传异常", e)
            logManager.error("上传异常: ${e.message}")
            return@withContext null
        } finally {
            // 清理临时文件
            tempFile?.delete()
        }
    }
    
    /**
     * 从URI创建临时文件
     */
    private fun createTempFileFromUri(uri: Uri): File? {
        return try {
            val inputStream: InputStream = context.contentResolver.openInputStream(uri) ?: return null
            val tempFile = File.createTempFile("upload_", ".jpg", context.cacheDir)
            
            FileOutputStream(tempFile).use { outputStream ->
                inputStream.copyTo(outputStream)
            }
            inputStream.close()
            
            tempFile
        } catch (e: Exception) {
            Log.e(TAG, "创建临时文件失败", e)
            null
        }
    }
    
    /**
     * 生成OSS上传签名
     * 参考TS实现的签名逻辑
     */
    private fun generateSignature(credentials: STSResponse, objectKey: String): SignatureData {
        // 1. 创建过期时间（1小时后）
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.HOUR, 1)
        val expiration = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(calendar.time)
        
        // 2. 创建policy
        val policyJson = JSONObject().apply {
            put("expiration", expiration)
            put("conditions", JSONArray())
        }
        
        val policyText = policyJson.toString()
        val policy = Base64.encodeToString(policyText.toByteArray(), Base64.NO_WRAP)
        
        // 3. 生成签名
        val signature = hmacSha1(policy, credentials.AccessKeySecret)
        
        return SignatureData(policy, signature)
    }
    
    /**
     * HMAC-SHA1签名
     */
    private fun hmacSha1(data: String, key: String): String {
        return try {
            val secretKeySpec = SecretKeySpec(key.toByteArray(), "HmacSHA1")
            val mac = Mac.getInstance("HmacSHA1")
            mac.init(secretKeySpec)
            val result = mac.doFinal(data.toByteArray())
            Base64.encodeToString(result, Base64.NO_WRAP)
        } catch (e: Exception) {
            Log.e(TAG, "签名生成失败", e)
            ""
        }
    }
    
    /**
     * 签名数据类
     */
    data class SignatureData(
        val policy: String,
        val signature: String
    )
}