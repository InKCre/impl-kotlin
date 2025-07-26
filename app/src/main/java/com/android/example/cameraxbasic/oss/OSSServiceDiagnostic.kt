package com.android.example.cameraxbasic.oss

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

/**
 * OSS服务诊断工具
 */
class OSSServiceDiagnostic(private val context: Context) {
    
    companion object {
        private const val TAG = "OSSServiceDiagnostic"
    }
    
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()
    
    /**
     * 全面诊断OSS配置和服务
     */
    suspend fun diagnoseOSSService(): String = withContext(Dispatchers.IO) {
        val report = StringBuilder()
        report.appendLine("=== OSS服务诊断报告 ===")
        report.appendLine("时间: ${java.util.Date()}")
        report.appendLine()
        
        // 1. 配置检查
        report.appendLine("1. 配置检查:")
        report.appendLine("   STS_API_URL: ${OSSConfig.STS_API_URL}")
        report.appendLine("   OSS_UPLOAD_URL: ${OSSConfig.OSS_UPLOAD_URL}")
        report.appendLine("   ENDPOINT: ${OSSConfig.ENDPOINT}")
        report.appendLine("   BUCKET_NAME: ${OSSConfig.BUCKET_NAME}")
        report.appendLine("   UPLOAD_FOLDER: ${OSSConfig.UPLOAD_FOLDER}")
        report.appendLine()
        
        // 2. 网络连接测试
        report.appendLine("2. 网络连接测试:")
        val networkResult = testNetworkConnection()
        report.appendLine("   结果: $networkResult")
        report.appendLine()
        
        // 3. STS服务基础连接测试
        report.appendLine("3. STS服务基础连接:")
        val stsBaseResult = testSTSBaseConnection()
        report.appendLine("   结果: $stsBaseResult")
        report.appendLine()
        
        // 4. STS API路径测试
        report.appendLine("4. STS API路径测试:")
        val apiPathResults = testSTSAPIPaths()
        report.appendLine(apiPathResults)
        
        // 5. OSS endpoint连通性测试
        report.appendLine("5. OSS Endpoint连通性:")
        val ossResult = testOSSEndpoint()
        report.appendLine("   结果: $ossResult")
        report.appendLine()
        
        // 6. OSS配置验证测试
        report.appendLine("6. OSS配置验证:")
        val ossConfigResult = testOSSConfiguration()
        report.appendLine("   结果: $ossConfigResult")
        report.appendLine()
        
        // 7. 问题分析和建议
        report.appendLine("7. 问题分析和建议:")
        val suggestions = generateSuggestions(stsBaseResult, apiPathResults, ossResult, ossConfigResult)
        report.appendLine(suggestions)
        
        report.appendLine("=== 诊断完成 ===")
        
        val finalReport = report.toString()
        Log.d(TAG, finalReport)
        return@withContext finalReport
    }
    
    private suspend fun testNetworkConnection(): String {
        return try {
            val request = Request.Builder()
                .url("https://www.baidu.com")
                .head()
                .build()
            
            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                "正常 (${response.code})"
            } else {
                "异常 (${response.code})"
            }
        } catch (e: Exception) {
            "失败: ${e.message}"
        }
    }
    
    private suspend fun testSTSBaseConnection(): String {
        return try {
            val request = Request.Builder()
                .url(OSSConfig.STS_API_URL)
                .head()
                .build()
            
            val response = client.newCall(request).execute()
            "状态码: ${response.code} - ${response.message}"
        } catch (e: Exception) {
            "连接失败: ${e.message}"
        }
    }
    
    private suspend fun testSTSAPIPaths(): String {
        val report = StringBuilder()
        
        // 测试当前的STS API
        val url = OSSConfig.STS_API_URL
        try {
            val request = Request.Builder()
                .url(url)
                .get()
                .build()
            
            val response = client.newCall(request).execute()
            val body = response.body?.string()
            
            if (response.isSuccessful) {
                report.appendLine("   ✓ STS API -> 成功 (${response.code})")
                if (body != null && body.contains("AccessKeyId")) {
                    report.appendLine("     响应包含STS凭证字段")
                    report.appendLine("     响应长度: ${body.length}字符")
                }
            } else {
                report.appendLine("   ✗ STS API -> 失败 (${response.code})")
                if (body != null) {
                    report.appendLine("     错误信息: ${body.take(100)}...")
                }
            }
        } catch (e: Exception) {
            report.appendLine("   ✗ STS API -> 异常: ${e.message}")
        }
        
        return report.toString()
    }
    
    private suspend fun testOSSEndpoint(): String {
        return try {
            val request = Request.Builder()
                .url(OSSConfig.ENDPOINT)
                .head()
                .build()
            
            val response = client.newCall(request).execute()
            "正常 (${response.code})"
        } catch (e: Exception) {
            "失败: ${e.message}"
        }
    }
    
    private suspend fun testOSSConfiguration(): String {
        return try {
            val stsService = STSService()
            val stsResult = stsService.getSTS()
            if (stsResult.isSuccess) {
                "STS凭证获取成功，配置有效"
            } else {
                "STS凭证获取失败，配置可能有问题"
            }
        } catch (e: Exception) {
            "验证异常: ${e.message}"
        }
    }
    
    private fun generateSuggestions(stsBase: String, apiPaths: String, ossEndpoint: String, ossConfig: String): String {
        val suggestions = StringBuilder()
        
        if (stsBase.contains("500")) {
            suggestions.appendLine("   • STS服务返回500错误，服务端可能有问题")
            suggestions.appendLine("   • 建议联系STS服务提供方检查服务状态")
        }
        
        if (!apiPaths.contains("✓")) {
            suggestions.appendLine("   • 所有STS API路径都失败")
            suggestions.appendLine("   • 可能的原因：")
            suggestions.appendLine("     - API路径不正确")
            suggestions.appendLine("     - 服务未部署或未启动")
            suggestions.appendLine("     - 角色名称不正确")
        }
        
        if (ossEndpoint.contains("失败")) {
            suggestions.appendLine("   • OSS endpoint连接失败")
            suggestions.appendLine("   • 检查endpoint配置是否正确")
        }
        
        if (ossConfig.contains("无效") || ossConfig.contains("异常")) {
            suggestions.appendLine("   • OSS配置验证失败")
            suggestions.appendLine("   • 可能的原因：")
            suggestions.appendLine("     - Bucket名称不正确")
            suggestions.appendLine("     - Endpoint配置错误")
            suggestions.appendLine("     - STS凭证权限不足")
        }
        
        suggestions.appendLine("   • 临时解决方案：")
        suggestions.appendLine("     - 可以使用模拟STS凭证进行测试")
        suggestions.appendLine("     - 确认STS服务正常后再使用真实凭证")
        suggestions.appendLine("   • 优化建议：")
        suggestions.appendLine("     - 使用标准的PutObject API")
        suggestions.appendLine("     - 启用CRC64校验确保数据完整性")
        suggestions.appendLine("     - 设置合适的超时和重试参数")
        
        return suggestions.toString()
    }
}