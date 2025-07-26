package com.android.example.cameraxbasic.oss

/**
 * STS响应数据模型 - 根据阿里云API文档定义
 */
data class STSResponse(
    val SecurityToken: String,
    val Expiration: String,
    val AccessKeySecret: String,
    val AccessKeyId: String
)

/**
 * STS错误响应数据模型
 */
data class STSErrorResponse(
    val resource: String? = null,
    val errmsg: String
)