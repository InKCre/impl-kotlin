package com.android.example.cameraxbasic.oss

/**
 * OSS配置示例文件
 * 复制此文件为 OSSConfig.kt 并填入你的实际配置
 */
object OSSConfigExample {
    // 阿里云OSS配置 - 请根据实际情况修改
    const val ENDPOINT = "https://oss-cn-hangzhou.aliyuncs.com" // 替换为你的OSS endpoint，如：https://oss-cn-beijing.aliyuncs.com
    const val BUCKET_NAME = "your-bucket-name" // 替换为你的bucket名称
    
    // STS服务配置
    const val STS_BASE_URL = "https://your-api-domain.com" // 替换为你的API域名，不要包含路径
    const val STS_ROLE = "oss_normal_op" // 根据API文档，这个值应该是固定的
    
    // 上传文件夹路径
    const val UPLOAD_FOLDER = "camera-photos/" // 图片在OSS中的存储路径前缀
    
    /*
    配置示例：
    
    1. ENDPOINT 示例：
       - 华东1（杭州）：https://oss-cn-hangzhou.aliyuncs.com
       - 华北2（北京）：https://oss-cn-beijing.aliyuncs.com
       - 华东2（上海）：https://oss-cn-shanghai.aliyuncs.com
       
    2. BUCKET_NAME 示例：
       - my-app-photos
       - company-camera-uploads
       
    3. STS_BASE_URL 示例：
       - https://api.yourcompany.com
       - https://backend.yourapp.com
       
    4. UPLOAD_FOLDER 示例：
       - photos/
       - uploads/camera/
       - images/$(date)/
    */
}