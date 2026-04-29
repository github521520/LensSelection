# 构建 Debug APK（需已安装 Android Studio 或 JDK17+AndroidSDK）
# 用法：在项目根目录右键 -> 使用 PowerShell 运行；或命令行执行：
#   powershell -ExecutionPolicy Bypass -File .\build-apk.ps1

param(
    [switch]$Release
)

$ErrorActionPreference = 'Stop'

function Resolve-Java {
    if ($env:JAVA_HOME -and (Test-Path "$env:JAVA_HOME\bin\java.exe")) { return $env:JAVA_HOME }
    $candidates = @(
        "$env:ProgramFiles\Android\Android Studio\jbr",
        "$env:ProgramFiles\Android\Android Studio\jre",
        "$env:ProgramFiles\Java\jdk-17",
        "$env:ProgramFiles\Eclipse Adoptium\jdk-17*",
        "$env:LOCALAPPDATA\Programs\Android Studio\jbr"
    )
    foreach ($c in $candidates) {
        $p = Get-Item $c -ErrorAction SilentlyContinue | Select-Object -First 1
        if ($p -and (Test-Path "$($p.FullName)\bin\java.exe")) { return $p.FullName }
    }
    throw "未找到 JDK。请安装 Android Studio 或 JDK 17，并设置 JAVA_HOME 环境变量。"
}

function Resolve-AndroidSdk {
    if ($env:ANDROID_HOME -and (Test-Path $env:ANDROID_HOME)) { return $env:ANDROID_HOME }
    if ($env:ANDROID_SDK_ROOT -and (Test-Path $env:ANDROID_SDK_ROOT)) { return $env:ANDROID_SDK_ROOT }
    $candidates = @(
        "$env:LOCALAPPDATA\Android\Sdk",
        "$env:USERPROFILE\AppData\Local\Android\Sdk",
        "D:\Android\Sdk",
        "E:\Android\Sdk"
    )
    foreach ($p in $candidates) {
        if (Test-Path $p) { return $p }
    }
    throw "未找到 Android SDK。请安装 Android Studio 并在 SDK Manager 中安装 API 34 平台。"
}

$java = Resolve-Java
$sdk  = Resolve-AndroidSdk
$env:JAVA_HOME    = $java
$env:ANDROID_HOME = $sdk
$env:Path         = "$java\bin;$env:Path"

Write-Host "JAVA_HOME    = $java" -ForegroundColor Cyan
Write-Host "ANDROID_HOME = $sdk"  -ForegroundColor Cyan

# 写入 local.properties 供 Gradle 识别 SDK
$props = "sdk.dir=" + ($sdk -replace '\\','\\\\')
Set-Content -Path "$PSScriptRoot\local.properties" -Value $props -Encoding ASCII

# 若 gradle wrapper jar 缺失，使用下载的 Gradle 执行一次 wrapper
$wrapperJar = "$PSScriptRoot\gradle\wrapper\gradle-wrapper.jar"
if (-not (Test-Path $wrapperJar)) {
    Write-Host "未检测到 gradle-wrapper.jar，正在下载 Gradle 8.5..." -ForegroundColor Yellow
    $gradleZip = "$env:TEMP\gradle-8.5-bin.zip"
    $gradleDir = "$env:TEMP\gradle-8.5"
    if (-not (Test-Path "$gradleDir\bin\gradle.bat")) {
        Invoke-WebRequest -Uri "https://services.gradle.org/distributions/gradle-8.5-bin.zip" -OutFile $gradleZip
        Expand-Archive $gradleZip -DestinationPath $env:TEMP -Force
    }
    & "$gradleDir\bin\gradle.bat" wrapper --gradle-version 8.5
}

$task = if ($Release) { 'assembleRelease' } else { 'assembleDebug' }
Write-Host "执行 gradlew :app:$task" -ForegroundColor Green
& "$PSScriptRoot\gradlew.bat" ":app:$task" --stacktrace

$outDir = if ($Release) { 'release' } else { 'debug' }
$apk = Get-ChildItem "$PSScriptRoot\app\build\outputs\apk\$outDir\*.apk" -ErrorAction SilentlyContinue | Select-Object -First 1
if ($apk) {
    Write-Host ""
    Write-Host "打包成功：$($apk.FullName)" -ForegroundColor Green
} else {
    Write-Host "打包完成，但未找到 APK 文件。" -ForegroundColor Yellow
}
