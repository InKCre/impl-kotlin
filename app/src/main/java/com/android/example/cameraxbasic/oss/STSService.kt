package com.android.example.cameraxbasic.oss

// LogDisplayManager已移除
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

/**
 * STS服务类，用于获取临时访问凭证
 */
class STSService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()
    
    private val gson = Gson()
    
    companion object {
        private const val TAG = "STSService"
        
        // 临时测试用的模拟STS凭证（仅用于调试）
        private const val USE_MOCK_STS = false // 设置为false使用真实API
    }
    
    /**
     * 获取STS临时凭证
     */
    suspend fun getSTS(): Result<STSResponse> = withContext(Dispatchers.IO) {
        val logManager = LogDisplayManager.getInstance()
        
        // 如果启用模拟模式，返回模拟凭证用于测试
        if (USE_MOCK_STS) {
            android.util.Log.w(TAG, "使用模拟STS凭证进行测试")
            logManager.warn("使用模拟STS凭证进行测试")
            return@withContext createMockSTSResponse()
        }
        
        try {
            // 使用正确的STS API地址
            val url = OSSConfig.STS_API_URL
            android.util.Log.d(TAG, "请求STS URL: $url")
            logManager.debug("请求STS URL: $url")
            
            val request = Request.Builder()
                .url(url)
                .get()
                .build()
            
            val response = client.newCall(request).execute()
            val responseBody = response.body?.string()
            
            android.util.Log.d(TAG, "STS响应状态: ${response.code}")
            android.util.Log.d(TAG, "STS响应内容: $responseBody")
            logManager.debug("STS响应状态: ${response.code}")
            
            if (response.isSuccessful && responseBody != null) {
                try {
                    val stsResponse = gson.fromJson(responseBody, STSResponse::class.java)
                    android.util.Log.d(TAG, "STS解析成功: AccessKeyId=${stsResponse.AccessKeyId}")
                    logManager.success("STS凭证获取成功")
                    logManager.debug("AccessKeyId: ${stsResponse.AccessKeyId.take(10)}...")
                    return@withContext Result.success(stsResponse)
                } catch (e: Exception) {
                    android.util.Log.e(TAG, "STS响应解析失败", e)
                    logManager.error("STS响应解析失败: ${e.message}")
                    logManager.debug("响应内容: ${responseBody.take(200)}...")
                    return@withContext Result.failure(e)
                }
            } else {
                val errorMessage = "HTTP ${response.code}: ${responseBody?.take(100) ?: "无响应内容"}"
                android.util.Log.w(TAG, "STS请求失败: $errorMessage")
                logManager.error("STS请求失败: $errorMessage")
                return@withContext Result.failure(Exception(errorMessage))
            }
            
        } catch (e: Exception) {
            android.util.Log.e(TAG, "STS请求异常", e)
            logManager.error("STS请求异常: ${e.message}")
            return@withContext Result.failure(e)
        }
    }
    
    /**
     * 创建模拟STS响应用于测试
     * 注意：这仅用于调试目的，实际生产环境需要真实的STS凭证
     */
    private fun createMockSTSResponse(): Result<STSResponse> {
        val mockResponse = STSResponse(
            SecurityToken = "mock_security_token_for_testing",
            Expiration = "2025-12-31T23:59:59Z",
            AccessKeySecret = "mock_access_key_secret",
            AccessKeyId = "mock_access_key_id"
        )
        
        android.util.Log.w(TAG, "返回模拟STS凭证: ${mockResponse.AccessKeyId}")
        LogDisplayManager.getInstance().warn("返回模拟STS凭证用于测试")
        return Result.success(mockResponse)
    }
}