# 迈德威视镜头选型 Android App

基于 [镜头选型App开发文档.md](./镜头选型App开发文档.md) 生成的工业镜头选型工具。

## 功能

- **计算器**：根据任意两个参数（工作距离 / 视野 / 焦距）计算第三个，支持按水平/垂直/对角视野方向计算
- **选型**：按系列、焦距、靶面、接口、搜索词多维度筛选；支持来自计算器的智能推荐排序
- **参考**：内置传感器靶面对照表、光学公式速查、接口法兰距表
- **详情**：完整规格参数、收藏、跳转官网

## 技术栈

- Kotlin 1.9 + Jetpack Compose + Material 3
- Room 2.6（带内嵌种子数据，首次启动自动填充）
- Hilt 依赖注入
- MVVM + Clean Architecture（data / domain / ui 三层）
- minSdk 26（Android 8.0），targetSdk 34

## 目录结构

```
app/src/main/java/com/mindvision/lensapp/
├── data/          数据层（Entity / DAO / Repository / SeedData）
├── domain/        领域层（模型 / 用例 / 光学计算器 / 推荐算法）
├── di/            Hilt Modules
└── ui/            UI 层（Theme / Navigation / 4 个 Screen + ViewModel）
```

## 构建与运行

本项目提供三种打包方式。

### 方案 A：GitHub Actions 云端自动打包（推荐）

无需本地环境：

1. 把整个项目 push 到 GitHub 仓库
2. 工作流 `.github/workflows/build.yml` 会自动运行，编译 Debug + Release APK
3. 在仓库 **Actions** 页面下载构件：`LensSelection-debug` / `LensSelection-release-unsigned`

### 方案 B：本地脚本一键打包

前置条件：已安装 **Android Studio**（自带 JDK 17 和 Android SDK）。

在项目根目录执行：

```powershell
powershell -ExecutionPolicy Bypass -File .\build-apk.ps1          # 打 Debug
powershell -ExecutionPolicy Bypass -File .\build-apk.ps1 -Release # 打 Release (未签名)
```

脚本会自动：
- 查找系统上的 JDK / Android SDK
- 写入 `local.properties`
- 首次下载 Gradle 8.5 并生成 wrapper
- 执行 `gradlew :app:assembleDebug`

输出路径：`app/build/outputs/apk/debug/app-debug.apk`

### 方案 C：Android Studio 手动打包

1. 用 Android Studio （Iguana / Jellyfish 及以上）打开 `e:/development/lens`
2. 等 Gradle 同步完毕（首次会下载依赖，若干分钟）
3. 菜单 **Build → Build App Bundle(s) / APK(s) → Build APK(s)**
4. 输出在 `app/build/outputs/apk/debug/app-debug.apk`

### Release 签名（可选）

Release 版本默认未签名。若需发布，用 Android Studio 的 **Build → Generate Signed Bundle / APK** 生成 keystore，
或在 `app/build.gradle.kts` 中配置 `signingConfigs`。

## 种子数据说明

`data/local/SeedData.kt` 中内嵌了覆盖 5 大系列的 25+ 款典型镜头样本，用于离线开发演示。
正式版本应按文档 §12 提供的官网 URL 用 Python 抓取并生成预置 SQLite 数据库，
放入 `app/src/main/assets/databases/lens_selection.db`，并在 `DatabaseModule` 中改用
`Room.databaseBuilder(...).createFromAsset("databases/lens_selection.db")`。
