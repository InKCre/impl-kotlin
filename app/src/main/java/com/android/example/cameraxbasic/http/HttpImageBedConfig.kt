package com.android.example.cameraxbasic.http

/**
 * HTTP图床配置
 */
object HttpImageBedConfig {
    /**
     * 图床服务器基础URL
     * 请根据实际部署的服务器地址修改此URL
     */
    const val BASE_URL = "https://dev-inkcre-file.zeabur.app"

    /**
     * 连接超时时间（秒）
     */
    const val CONNECT_TIMEOUT = 30

    /**
     * 读取超时时间（秒）
     */
    const val READ_TIMEOUT = 60

    /**
     * 写入超时时间（秒）
     */
    const val WRITE_TIMEOUT = 60
}
