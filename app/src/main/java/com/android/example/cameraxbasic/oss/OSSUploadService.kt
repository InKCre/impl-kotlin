package com.android.example.cameraxbasic.oss

import android.content.Context
import android.net.Uri
import android.util.Log
import com.alibaba.sdk.android.oss.ClientConfiguration
import com.alibaba.sdk.android.oss.OSS
import com.alibaba.sdk.android.oss.OSSClient
import com.alibaba.sdk.android.oss.common.auth.OSSCredentialProvider
import com.alibaba.sdk.android.oss.common.auth.OSSStsTokenCredentialProvider
import com.alibaba.sdk.android.oss.model.PutObjectRequest
import com.alibaba.sdk.android.oss.model.ObjectMetadata
import com.alibaba.sdk.android.oss.common.OSSLog
import com.android.example.cameraxbasic.utils.LogDisplayManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.*

/**
 * OSS上传服务类
 */
class OSSUploadService(private val context: Context) {
    private val stsService = STSService()
    private var ossClient: OSS? = null
    private var currentSTS: STSResponse? = null
    
    companion object {
        private const val TAG = "OSSUploadService"
    }
    
    /**
     * 初始化OSS客户端
     */
    private suspend fun initOSSClient(): Boolean {
        val logManager = LogDisplayManager.getInstance()
        return try {
            logManager.info("开始初始化OSS客户端...")
            logManager.debug("配置信息: Endpoint=${OSSConfig.ENDPOINT}, Bucket=${OSSConfig.BUCKET_NAME}")
            
            // 获取STS凭证
            val stsResult = stsService.getSTS()
            if (stsResult.isFailure) {
                Log.e(TAG, "获取STS凭证失败: ${stsResult.exceptionOrNull()?.message}")
                logManager.error("获取STS凭证失败")
                return false
            }
            
            currentSTS = stsResult.getOrNull()
            val sts = currentSTS ?: return false
            
            logManager.debug("STS凭证: AccessKeyId=${sts.AccessKeyId.take(10)}...")
            
            // 创建凭证提供者
            val credentialProvider: OSSCredentialProvider = OSSStsTokenCredentialProvider(
                sts.AccessKeyId,
                sts.AccessKeySecret,
                sts.SecurityToken
            )
            
            // 创建客户端配置 - 根据阿里云最佳实践优化
            val conf = ClientConfiguration().apply {
                connectionTimeout = 30 * 1000 // 连接超时30秒
                socketTimeout = 30 * 1000 // socket超时30秒
                maxConcurrentRequest = 3 // 移动端建议较少并发
                maxErrorRetry = 3 // 增加重试次数
                // 启用CRC校验
                isCheckCRC64 = true
            }
            
            // 启用OSS SDK日志
            OSSLog.enableLog()
            
            // 创建OSS客户端
            ossClient = OSSClient(context, OSSConfig.ENDPOINT, credentialProvider, conf)
            
            Log.d(TAG, "OSS客户端初始化成功")
            logManager.success("OSS客户端初始化成功")
            true
        } catch (e: Exception) {
            Log.e(TAG, "初始化OSS客户端失败", e)
            logManager.error("初始化OSS客户端失败: ${e.message}")
            false
        }
    }
    
    /**
     * 上传图片到OSS - 根据阿里云PutObject最佳实践优化
     * @param imageUri 图片URI
     * @return 上传成功返回图片URL，失败返回null
     */
    suspend fun uploadImage(imageUri: Uri): String? = withContext(Dispatchers.IO) {
        val logManager = LogDisplayManager.getInstance()
        var inputStream: InputStream? = null
        
        try {
            logManager.info("开始上传图片...")
            logManager.debug("图片URI: $imageUri")
            
            // 初始化OSS客户端
            if (!initOSSClient()) {
                logManager.error("OSS客户端初始化失败")
                return@withContext null
            }
            
            val client = ossClient ?: return@withContext null
            
            // 生成唯一的文件名和对象键
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.getDefault()).format(Date())
            val objectKey = "${OSSConfig.UPLOAD_FOLDER}photo_$timestamp.jpg"
            
            logManager.debug("对象键: $objectKey")
            
            // 创建对象元数据
            val metadata = ObjectMetadata().apply {
                contentType = "image/jpeg"
                // 设置缓存控制
                cacheControl = "max-age=31536000" // 1年缓存
                // 设置自定义元数据
                addUserMetadata("upload-source", "camera-app")
                addUserMetadata("upload-time", timestamp)
            }
            
            // 创建上传请求 - 使用URI构造函数
            val putRequest = PutObjectRequest(OSSConfig.BUCKET_NAME, objectKey, imageUri)
            putRequest.metadata = metadata
            
            // 设置上传进度回调
            putRequest.progressCallback = com.alibaba.sdk.android.oss.callback.OSSProgressCallback<PutObjectRequest> { _, currentSize, totalSize ->
                val progress = if (totalSize > 0) {
                    (currentSize.toFloat() / totalSize * 100).toInt()
                } else 0
                
                Log.d(TAG, "上传进度: $progress% ($currentSize/$totalSize)")
                
                // 每25%显示一次进度，避免日志过多
                if (progress % 25 == 0 && progress > 0) {
                    logManager.info("上传进度: $progress% (${currentSize / 1024}KB/${totalSize / 1024}KB)")
                }
            }
            
            logManager.info("开始执行上传...")
            
            // 执行上传
            val putResult = client.putObject(putRequest)
            
            logManager.debug("上传响应状态码: ${putResult.statusCode}")
            logManager.debug("ETag: ${putResult.eTag}")
            logManager.debug("RequestId: ${putResult.requestId}")
            
            if (putResult.statusCode == 200) {
                // 构建图片访问URL - 使用标准格式
                val imageUrl = buildImageUrl(objectKey)
                
                Log.d(TAG, "图片上传成功: $imageUrl")
                logManager.success("图片上传成功!")
                logManager.info("图片URL: $imageUrl")
                logManager.debug("ETag: ${putResult.eTag}")
                
                return@withContext imageUrl
            } else {
                Log.e(TAG, "图片上传失败，状态码: ${putResult.statusCode}")
                logManager.error("图片上传失败，状态码: ${putResult.statusCode}")
                logManager.error("RequestId: ${putResult.requestId}")
                return@withContext null
            }
            
        } catch (e: com.alibaba.sdk.android.oss.ClientException) {
            // 客户端异常（网络、参数等）
            Log.e(TAG, "OSS客户端异常", e)
            logManager.error("客户端异常: ${e.message}")
            return@withContext null
        } catch (e: com.alibaba.sdk.android.oss.ServiceException) {
            // 服务端异常（权限、配置等）
            Log.e(TAG, "OSS服务异常", e)
            logManager.error("服务异常: ${e.errorCode} - ${e.message}")
            logManager.error("RequestId: ${e.requestId}")
            return@withContext null
        } catch (e: Exception) {
            Log.e(TAG, "上传图片异常", e)
            logManager.error("上传异常: ${e.message}")
            return@withContext null
        } finally {
            // 清理资源
            inputStream?.close()
        }
    }
    
    /**
     * 构建图片访问URL
     */
    private fun buildImageUrl(objectKey: String): String {
        return if (OSSConfig.ENDPOINT.contains(OSSConfig.BUCKET_NAME)) {
            // 如果endpoint已包含bucket名称
            "${OSSConfig.ENDPOINT}/$objectKey"
        } else {
            // 标准格式：https://bucket-name.endpoint-domain/object-key
            val endpointDomain = OSSConfig.ENDPOINT.replace("https://", "")
            "https://${OSSConfig.BUCKET_NAME}.$endpointDomain/$objectKey"
        }
    }
    
    /**
     * 验证OSS配置
     */
    suspend fun validateOSSConfiguration(): Boolean = withContext(Dispatchers.IO) {
        val logManager = LogDisplayManager.getInstance()
        try {
            logManager.info("开始验证OSS配置...")
            
            // 初始化OSS客户端
            if (!initOSSClient()) {
                logManager.error("OSS客户端初始化失败")
                return@withContext false
            }
            
            val client = ossClient ?: return@withContext false
            
            // 尝试列举bucket中的对象（只获取1个）
            val listRequest = com.alibaba.sdk.android.oss.model.ListObjectsRequest(OSSConfig.BUCKET_NAME).apply {
                maxKeys = 1
                prefix = OSSConfig.UPLOAD_FOLDER
            }
            
            val listResult = client.listObjects(listRequest)
            
            if (listResult.statusCode == 200) {
                logManager.success("OSS配置验证成功")
                logManager.info("Bucket: ${OSSConfig.BUCKET_NAME}")
                logManager.info("Endpoint: ${OSSConfig.ENDPOINT}")
                return@withContext true
            } else {
                logManager.error("OSS配置验证失败，状态码: ${listResult.statusCode}")
                return@withContext false
            }
            
        } catch (e: com.alibaba.sdk.android.oss.ClientException) {
            logManager.error("客户端配置错误: ${e.message}")
            return@withContext false
        } catch (e: com.alibaba.sdk.android.oss.ServiceException) {
            logManager.error("服务配置错误: ${e.errorCode} - ${e.message}")
            return@withContext false
        } catch (e: Exception) {
            logManager.error("配置验证异常: ${e.message}")
            return@withContext false
        }
    }
    
    /**
     * 释放资源
     */
    fun release() {
        ossClient = null
        currentSTS = null
    }
}