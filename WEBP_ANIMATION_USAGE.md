# WebP动画使用说明

## 🎯 当前状态

✅ **编译成功** - 所有代码已修复并可正常构建
✅ **循环播放问题已解决** - 动画只播放一次后自动停止
✅ **配置化管理** - 可以轻松调整动画时长

## 🎬 动画效果

- **触发方式**: 每次拍照时自动播放
- **播放时长**: 2.5秒（可配置）
- **播放次数**: 只播放一次，不循环
- **显示效果**: 全屏覆盖，播放完成后自动隐藏

## ⚙️ 配置调整

### 调整动画时长

编辑 `app/src/main/java/com/android/example/cameraxbasic/config/AnimationConfig.kt`：

```kotlin
const val WEBP_ANIMATION_DURATION = 2500L // 改为你需要的时长（毫秒）
```

**常用时长参考：**
- `1500L` = 1.5秒
- `2000L` = 2秒  
- `2500L` = 2.5秒（当前设置）
- `3000L` = 3秒
- `4000L` = 4秒

### 开启/关闭调试日志

```kotlin
const val DEBUG_ANIMATION = true  // true=开启，false=关闭
```

## 📱 测试步骤

1. **构建应用**:
   ```bash
   export JAVA_HOME=/Library/Java/JavaVirtualMachines/jdk-17.jdk/Contents/Home
   ./gradlew assembleDebug
   ```

2. **安装到设备**:
   ```bash
   adb install app/build/outputs/apk/debug/app-debug.apk
   ```

3. **测试拍照**:
   - 点击屏幕任意位置拍照
   - 观察WebP动画是否播放
   - 确认动画播放完成后停止

4. **调整时长**（如需要）:
   - 观察动画实际播放时长
   - 修改`WEBP_ANIMATION_DURATION`值
   - 重新构建和测试

## 🐛 调试方法

### 查看动画日志
```bash
adb logcat | grep "SimpleWebPAnimation"
```

### 常见日志信息
- `"开始播放WebP动画，持续时间: XXXXms"` - 动画开始播放
- `"停止动画"` - 动画停止
- `"手动停止动画"` - 手动停止（如连续拍照）

### 性能监控
```bash
# 查看内存使用
adb shell dumpsys meminfo com.android.example.cameraxbasic

# 查看CPU使用
adb shell top | grep cameraxbasic
```

## 🔧 常见问题

### Q: 动画播放时间太短/太长？
A: 修改`AnimationConfig.kt`中的`WEBP_ANIMATION_DURATION`值

### Q: 动画不显示？
A: 检查：
1. `analyze.webp`文件是否在`app/src/main/res/drawable/`目录
2. 设备Android版本是否支持（需要API 28+）
3. 查看日志是否有错误信息

### Q: 连续拍照时动画异常？
A: 这是正常的，连续拍照会停止当前动画并开始新的动画

### Q: 想要更换动画文件？
A: 将新的WebP文件重命名为`analyze.webp`，替换原文件即可

## 📋 文件结构

```
app/src/main/
├── res/drawable/
│   └── analyze.webp                    # 你的动画文件
├── java/.../config/
│   └── AnimationConfig.kt              # 动画配置
├── java/.../views/
│   └── SimpleWebPAnimationView.kt      # 动画播放器
└── res/layout/
    ├── camera_ui_container.xml         # 竖屏布局
    └── layout-land/camera_ui_container.xml # 横屏布局
```

## 🚀 下一步

1. **测试当前效果** - 看看2.5秒是否合适
2. **调整时长** - 根据你的WebP文件实际时长调整
3. **优化体验** - 根据使用感受微调参数

现在你的WebP动画应该能正常工作了！每次拍照播放一次，不会循环播放。🎉