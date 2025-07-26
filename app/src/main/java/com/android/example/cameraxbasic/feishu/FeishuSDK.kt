package com.android.example.cameraxbasic.feishu

import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.IOException

/**
 * 飞书 SDK Kotlin 版本
 * 用于与飞书开放平台 API 进行交互
 */
class FeishuSDK private constructor(
    private val accessToken: String
) {

    private val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val original = chain.request()
            val requestBuilder = original.newBuilder()
                .header("Authorization", "Bearer $accessToken")
            chain.proceed(requestBuilder.build())
        }
        .build()

    private val gson = Gson()

    companion object {
        private const val BASE_URL = "https://open.feishu.cn/open-apis"

        /**
         * 获取飞书应用的访问令牌
         *
         * @param appId 应用 ID
         * @param appSecret 应用 Secret
         * @return 访问令牌，失败时返回错误信息
         */
        suspend fun getAccessToken(appId: String, appSecret: String): String = withContext(Dispatchers.IO) {
            val client = OkHttpClient()
            val gson = Gson()

            val requestBody = JsonObject().apply {
                addProperty("app_id", appId)
                addProperty("app_secret", appSecret)
            }

            val request = Request.Builder()
                .url("$BASE_URL/auth/v3/tenant_access_token/internal/")
                .post(requestBody.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()

            try {
                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        val responseBody = response.body?.string()
                        val jsonResponse = gson.fromJson(responseBody, JsonObject::class.java)
                        jsonResponse.get("tenant_access_token")?.asString ?: "获取令牌失败"
                    } else {
                        "${response.code}, ${response.body?.string()}"
                    }
                }
            } catch (e: Exception) {
                "网络请求失败: ${e.message}"
            }
        }

        /**
         * 创建 FeishuSDK 实例
         *
         * @param accessToken 访问令牌
         */
        fun create(accessToken: String) = FeishuSDK(accessToken)
    }

    /**
     * 上传媒体文件
     *
     * @param file 要上传的文件
     * @param fileName 文件名
     * @param parentNode 媒体文件所属节点的 token
     * @param parentType 媒体文件所属类型，默认为 "explorer"
     * @return 成功时返回文件 token，失败时返回错误信息
     */
    suspend fun uploadMedia(
        file: File,
        fileName: String? = null,
        parentNode: String,
        parentType: String = "explorer"
    ): String = withContext(Dispatchers.IO) {

        val actualFileName = fileName ?: file.name
        val fileSize = file.length()

        // 构建 multipart 请求体
        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("file_name", actualFileName)
            .addFormDataPart("parent_type", parentType)
            .addFormDataPart("parent_node", parentNode)
            .addFormDataPart("size", fileSize.toString())
            .addFormDataPart(
                "file",
                actualFileName,
                file.asRequestBody("application/octet-stream".toMediaType())
            )
            .build()

        val request = Request.Builder()
            .url("$BASE_URL/drive/v1/medias/upload_all")
            .post(requestBody)
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val responseBody = response.body?.string()
                    val jsonResponse = gson.fromJson(responseBody, JsonObject::class.java)
                    val data = jsonResponse.getAsJsonObject("data")
                    data?.get("file_token")?.asString ?: "None"
                } else {
                    "${response.code}, ${response.body?.string()}"
                }
            }
        } catch (e: IOException) {
            "网络请求失败: ${e.message}"
        }
    }

    /**
     * 上传媒体文件（字节数组版本）
     *
     * @param fileBytes 文件的字节数组
     * @param fileName 文件名
     * @param parentNode 媒体文件所属节点的 token
     * @param parentType 媒体文件所属类型，默认为 "bitable_file"
     * @return 成功时返回文件 token，失败时返回错误信息
     */
    suspend fun uploadMedia(
        fileBytes: ByteArray,
        fileName: String,
        parentNode: String,
        parentType: String = "bitable_file"
    ): String = withContext(Dispatchers.IO) {

        val fileSize = fileBytes.size

        // 构建 multipart 请求体
        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("file_name", fileName)
            .addFormDataPart("parent_type", parentType)
            .addFormDataPart("parent_node", parentNode)
            .addFormDataPart("size", fileSize.toString())
            .addFormDataPart(
                "file",
                fileName,
                fileBytes.toRequestBody("application/octet-stream".toMediaType())
            )
            .build()

        val request = Request.Builder()
            .url("$BASE_URL/drive/v1/medias/upload_all")
            .post(requestBody)
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val responseBody = response.body?.string()
                    val jsonResponse = gson.fromJson(responseBody, JsonObject::class.java)
                    val data = jsonResponse.getAsJsonObject("data")
                    data?.get("file_token")?.asString ?: "None"
                } else {
                    "${response.code}, ${response.body?.string()}"
                }
            }
        } catch (e: IOException) {
            "网络请求失败: ${e.message}"
        }
    }

    /**
     * 通过链接下载媒体文件
     *
     * @param fileToken 媒体文件的 token
     * @return 成功时返回下载链接，失败时返回错误信息
     */
    suspend fun downloadMediaByLink(fileToken: String): String = withContext(Dispatchers.IO) {

        val request = Request.Builder()
            .url("$BASE_URL/drive/v1/medias/batch_get_tmp_download_url")
            .get()
            .build()

        // 将参数添加到 URL 中
        val urlBuilder = request.url.newBuilder()
        urlBuilder.addQueryParameter("file_tokens", gson.toJson(listOf(fileToken)))

        val finalRequest = request.newBuilder()
            .url(urlBuilder.build())
            .build()

        try {
            client.newCall(finalRequest).execute().use { response ->
                if (response.isSuccessful) {
                    val responseBody = response.body?.string()
                    val jsonResponse = gson.fromJson(responseBody, JsonObject::class.java)
                    val data = jsonResponse.getAsJsonObject("data")
                    val tmpDownloadUrls = data?.getAsJsonArray("tmp_download_urls")
                    if (tmpDownloadUrls != null && tmpDownloadUrls.size() > 0) {
                        val firstUrl = tmpDownloadUrls[0].asJsonObject
                        firstUrl.get("tmp_download_url")?.asString ?: "None"
                    } else {
                        "None"
                    }
                } else {
                    "${response.code}, ${response.body?.string()}"
                }
            }
        } catch (e: IOException) {
            "网络请求失败: ${e.message}"
        }
    }
}
