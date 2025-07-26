package com.android.example.cameraxbasic.oss

/** OSS配置类 */
object OSSConfig {
    // 阿里云OSS配置 - 请根据实际情况修改
    const val ENDPOINT = "https://oss-cn-hangzhou.aliyuncs.com" // 替换为你的OSS endpoint
    const val BUCKET_NAME = "dev-inkcre" // 替换为你的bucket名称

    // STS服务配置 - 使用正确的API地址
    const val STS_API_URL = "https://dev-inkcre-sts.zeabur.app/get_sts_token"
    
    // OSS上传配置
    const val OSS_UPLOAD_URL = "https://dev-inkcre.oss-cn-hangzhou.aliyuncs.com" // Bucket上传URL

    // 上传文件夹路径
    const val UPLOAD_FOLDER = "camera-photos/"
}
