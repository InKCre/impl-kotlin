# Android Camera 应用修改说明

## 修改概述
根据需求，对标准的Android Camera应用进行了以下修改：

## 主要功能变更

### 1. 移除的功能
- ✅ 删除快门按钮
- ✅ 删除翻转相机按钮  
- ✅ 删除相册入口按钮

### 2. 新增功能

#### 音量显示
- ✅ 在画面左上方显示当前音量数据
- 实时更新音量变化

#### 黑色图层
- ✅ 在界面顶部叠加全屏纯黑图层
- 用户看到的是纯黑界面
- 可通过右下角按钮切换显示/隐藏

#### 拍照触发方式
- ✅ 点击屏幕任意位置拍摄照片
- ✅ 音量键（上/下）拍摄照片
- ✅ 音量发生变化时自动拍摄照片

#### 控制按钮
- ✅ 右下角小圆灰色按钮，用于切换黑色图层的显示/隐藏

## 技术实现

### 权限添加
```xml
<uses-permission android:name="android.permission.MODIFY_AUDIO_SETTINGS" />
```

### 布局修改
- 修改 `camera_ui_container.xml` 和 `camera_ui_container.xml` (横屏版本)
- 移除原有按钮，添加音量显示TextView、黑色图层View和切换按钮

### 代码修改
- 添加音量监听功能
- 实现黑色图层切换逻辑
- 重构拍照触发机制
- 添加屏幕点击监听

### 新增方法
- `updateVolumeDisplay()`: 更新音量显示
- `toggleBlackOverlay()`: 切换黑色图层显示
- `takePicture()`: 统一的拍照方法

## 新增功能：阿里云OSS图片上传

### OSS上传功能
- ✅ 拍照完成后自动上传到阿里云OSS
- ✅ 使用STS临时凭证进行安全上传
- ✅ 上传成功后显示提示信息
- ✅ 上传失败时显示错误信息

### 技术实现
- 集成阿里云OSS Android SDK
- 实现STS凭证获取服务
- 异步上传，不阻塞UI
- 完整的错误处理和日志记录

### 配置要求
在使用前需要配置OSS相关参数，详见 `OSS_SETUP.md` 文件。

## 新增功能：WebP拍摄动画

### 动画功能
- ✅ 拍照时播放自定义WebP动画
- ✅ 全屏动画效果，提供视觉反馈
- ✅ 支持Android P+的AnimatedImageDrawable
- ✅ 低版本设备降级处理
- ✅ 自动播放和停止

### 技术特点
- 使用原生AnimatedImageDrawable确保性能
- 完整的兼容性处理
- 自定义动画播放器
- 详细的使用说明，见 `WEBP_ANIMATION_GUIDE.md`

## 构建说明
项目需要使用Java 17进行构建：
```bash
export JAVA_HOME=/Library/Java/JavaVirtualMachines/jdk-17.jdk/Contents/Home
./gradlew assembleDebug
```

## 文件修改列表
1. `app/src/main/AndroidManifest.xml` - 添加音量权限和网络权限
2. `app/src/main/res/layout/camera_ui_container.xml` - 重新设计UI布局
3. `app/src/main/res/layout-land/camera_ui_container.xml` - 横屏布局
4. `app/src/main/java/com/android/example/cameraxbasic/MainActivity.kt` - 音量键处理
5. `app/src/main/java/com/android/example/cameraxbasic/fragments/CameraFragment.kt` - 主要功能实现和OSS上传
6. `app/src/main/res/drawable/circle_gray_background.xml` - 圆形按钮背景
7. `app/src/main/res/drawable/ic_visibility.xml` - 可见性图标
8. `app/build.gradle` - 添加OSS SDK和网络库依赖

## 新增文件列表
1. `app/src/main/java/com/android/example/cameraxbasic/oss/OSSConfig.kt` - OSS配置类
2. `app/src/main/java/com/android/example/cameraxbasic/oss/STSResponse.kt` - STS响应数据类
3. `app/src/main/java/com/android/example/cameraxbasic/oss/STSService.kt` - STS服务类
4. `app/src/main/java/com/android/example/cameraxbasic/oss/OSSUploadService.kt` - OSS上传服务类
5. `app/src/main/java/com/android/example/cameraxbasic/views/WebPAnimationView.kt` - WebP动画播放器
6. `app/src/main/res/drawable/analyze.webp` - 拍摄动画文件
7. `OSS_SETUP.md` - OSS配置说明文档
8. `WEBP_ANIMATION_GUIDE.md` - WebP动画使用指南

## 使用说明
1. 启动应用后会看到纯黑屏幕
2. 左上角显示当前音量数值
3. 点击屏幕任意位置可拍照
4. 按音量键可拍照
5. 调整系统音量时会自动拍照
6. 点击右下角灰色圆形按钮可切换黑色图层的显示/隐藏