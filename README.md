# 适老通话（ElderlyPhone）

> 面向老年人的极简通话应用，让老年人也能轻松使用智能手机打电话。

## 介绍

**适老通话** 是一款专为老年人设计的 Android 通话应用，致力于降低老年人使用智能手机的门槛。应用采用大按钮、高对比度界面、粤语语音播报等适老化设计，涵盖联系人管理、快捷拨号、紧急呼叫等核心功能，让老年人只需简单操作即可完成通话。

## 核心功能

### 语音反馈
所有操作均配有粤语预录音播报，降低使用门槛：
- 按键播报：按数字键时播报对应数字
- 状态播报：拨号盘、紧急呼叫、通话结束等操作均有语音提示
- 联系人播报：点击联系人时播放录音的联系人姓名
- TTS 备用：预录音不可用时自动回退到 TextToSpeech（粤语 zh-HK → 系统默认语言）

### 联系人管理
- 大照片卡片展示，直观识别
- 双击卡片即可拨打联系人电话
- 添加联系人需：拍照/选图 + 录音（语音报名）+ 填写电话和名称
- 支持标记常用联系人
- 长按主屏空白区域进入设置页面

### 紧急呼叫
- 长按紧急按钮 2 秒自动拨打紧急号码（默认 110）
- 紧急号码可在设置中自定义
- 长按时触发语音播报 "打紧紧急电话" + 长震动反馈

### 拨号盘
- 超大数字按钮（88dp），适合手指粗大的老年人
- 按键语音播报 + 短震动反馈
- 删除键支持长按清空

### 通话界面
- 显示联系人照片
- 通话中支持免提/静音切换
- 通话结束后语音提示 + 自动返回主界面

### 沉浸式体验
- 隐藏状态栏，防止老人误触退出
- 返回按钮被拦截在应用内，只能通过 Home 键退出
- 高对比度配色，色弱友好

## 技术架构

```
├── app/
│   ├── data/                     # 数据层
│   │   ├── local/                # Room 数据库（AppDatabase, ContactDao）
│   │   ├── model/                # Contact 实体
│   │   └── repository/           # ContactRepository
│   ├── service/                  # 系统服务封装
│   │   ├── PhoneCallManager      # 电话拨打 & 紧急号码管理
│   │   └── VoiceFeedbackManager  # 语音反馈管理（预录音 → TTS → 震动）
│   ├── ui/                       # UI 层
│   │   ├── home/                 # 主页（联系人网格、紧急按钮、底部导航）
│   │   ├── dialpad/              # 拨号盘
│   │   ├── setup/                # 联系人管理 & 编辑（面向照护者）
│   │   └── call/                 # 通话中界面
│   ├── util/                     # 工具类
│   │   ├── AudioPlayer           # 音频播放（assets + 文件系统）
│   │   ├── AudioRecorder         # AMR 音频录制
│   │   ├── PermissionsHelper     # 权限请求封装
│   │   └── PhotoUtils            # 图片裁剪/缩放/保存
│   └── widget/                   # 自定义控件
│       └── PhotoContactView      # 联系人照片卡片
```

| 类别 | 技术选型 |
|------|---------|
| 语言 | Kotlin, Java 17 |
| Android | minSdk 21, targetSdk 34, compileSdk 34 |
| 架构 | MVVM (ViewModel + Repository + Room) |
| UI | ViewBinding, Fragment, 自定义 View |
| 数据库 | Room (contacts 表) |
| 图片加载 | Coil |
| 权限 | PermissionX |
| 网络 | OkHttp（预留扩展） |
| 相机 | CameraX |
| 音频 | MediaPlayer + MediaRecorder (AMR_NB) |
| 语音 | TextToSpeech (粤语 zh-HK 回退) |

## 编译安装

### 环境要求
- Android Studio Hedgehog 或更高版本
- Android SDK 34 (API 34)
- Gradle 8.2+ (wrapper 已包含)

### 构建步骤

```bash
# 克隆项目
git clone https://gitee.com/your-username/suitable-for-aging---app.git
cd suitable-for-aging---app

# 调试构建
./gradlew assembleDebug

# 安装到设备
./gradlew installDebug

# 发布构建
./gradlew assembleRelease
```

也可以直接用 Android Studio 打开项目，点击 Run 即可。

## 权限说明

| 权限 | 用途 |
|------|------|
| `CALL_PHONE` | 直接拨打电话 |
| `READ_PHONE_STATE` | 监听通话状态（接通/挂断） |
| `READ_CONTACTS` | 读取系统联系人（预留） |
| `CAMERA` | 拍摄联系人照片 |
| `RECORD_AUDIO` | 录制联系人语音报名 |
| `INTERNET` | TTS 和网络功能预留 |
| `WAKE_LOCK` | 保持屏幕唤醒 |

## 项目统计

- **Kotlin 文件**: 17 个
- **布局文件**: 9 个
- **音频资源**: 23 个 MP3（粤语预录音）
- **自定义 Drawable**: 11 个

## 参与贡献

1. Fork 本仓库
2. 新建 `Feat_xxx` 分支
3. 提交代码
4. 新建 Pull Request

## 开源协议

[待补充]

## 联系方式

- 作者: [Your Name]
- 邮箱: [Your Email]

## 相关链接

- Gitee 官方博客: [blog.gitee.com](https://blog.gitee.com)
- 探索优秀开源项目: [https://gitee.com/explore](https://gitee.com/explore)
- GVP 最有价值开源项目: [https://gitee.com/gvp](https://gitee.com/gvp)
- Gitee 使用手册: [https://gitee.com/help](https://gitee.com/help)
