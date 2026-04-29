# 迈德威视镜头选型 Android App — 开发文档

> 版本：v1.0  
> 日期：2026-04-29  
> 目标平台：Android 8.0+ (API 26+)  

---

## 1. 项目概述

### 1.1 项目背景

工业相机镜头选型是机器视觉项目中的关键环节。迈德威视（MindVision）官网  
`https://www.mindvision.com.cn/lectotype` 提供了在线镜头选型系统，但缺乏移动端支持。  
本项目旨在开发一款 Android App，将官网的镜头选型功能移植到移动端，方便工程师在工业现场  
快速完成镜头参数计算与型号匹配。

### 1.2 项目目标

- 内置迈德威视全部工业镜头产品数据（FA镜头、远心镜头、大靶面镜头、线扫镜头、红外镜头）
- 提供基于光学公式的参数计算器（焦距 / 工作距离 / 视野互算）
- 提供多维度产品筛选功能（焦距、靶面、接口、工作距离等）
- 展示完整的产品规格参数与图片
- 支持离线使用（数据本地化存储）

### 1.3 目标用户

工业视觉工程师、自动化设备集成商、机器视觉方案设计人员

---

## 2. 需求分析

### 2.1 功能需求

| 编号 | 功能模块 | 功能描述 | 优先级 |
|------|---------|---------|--------|
| F-01 | 参数计算器 | 输入传感器尺寸、工作距离、视野中任意两个，计算第三个 | P0 |
| F-02 | 参数计算器 | 支持三种计算模式切换（求焦距/求工作距离/求视野） | P0 |
| F-03 | 参数计算器 | 内置常用传感器靶面尺寸换算表 | P0 |
| F-04 | 选型筛选 | 按焦距范围筛选（滑动条） | P0 |
| F-05 | 选型筛选 | 按靶面尺寸筛选（多选） | P0 |
| F-06 | 选型筛选 | 按接口类型筛选（C口/F口/M58等） | P0 |
| F-07 | 选型筛选 | 按镜头系列筛选（FA/远心/大靶面/线扫/红外） | P1 |
| F-08 | 选型筛选 | 按工作距离范围筛选 | P1 |
| F-09 | 选型筛选 | 多条件组合筛选，实时更新匹配结果 | P0 |
| F-10 | 产品列表 | 卡片式展示筛选结果，包含型号、焦距、靶面、接口、最小物距 | P0 |
| F-11 | 产品详情 | 完整参数展示 + 产品图片 | P1 |
| F-12 | 产品详情 | 收藏/对比功能 | P2 |
| F-13 | 数据管理 | 预置全部镜头数据，首次启动无需联网 | P0 |
| F-14 | 数据管理 | 支持后续推送更新产品数据库 | P2 |
| F-15 | 靶面参考 | 传感器规格对照表（规格-宽高-对角线） | P1 |
| F-16 | 靶面参考 | 靶面尺寸与焦距/视野关系的可视化图表 | P2 |

### 2.2 非功能需求

| 编号 | 需求项 | 描述 |
|------|-------|------|
| NF-01 | 性能 | 筛选结果响应时间 < 200ms |
| NF-02 | 离线 | 所有功能离线可用，无网络依赖 |
| NF-03 | 兼容性 | 支持 Android 8.0 ~ 14，适配手机和平板 |
| NF-04 | 国际化 | 中文界面，数据保留英文型号 |
| NF-05 | 包体积 | APK < 15MB（含全部产品数据） |

---

## 3. 系统架构

### 3.1 架构选型

采用 **MVVM + Clean Architecture** 分层架构：

```
┌─────────────────────────────────────┐
│           UI Layer (Compose)         │
│  CalculatorScreen / SelectionScreen  │
│  DetailScreen / ReferenceScreen      │
├─────────────────────────────────────┤
│       ViewModel Layer                │
│  CalculatorVM / SelectionVM          │
│  DetailVM / ReferenceVM              │
├─────────────────────────────────────┤
│       Domain Layer (Use Cases)       │
│  CalculateFocalLengthUseCase         │
│  FilterLensesUseCase                 │
│  GetLensDetailUseCase                │
├─────────────────────────────────────┤
│       Data Layer                     │
│  LensRepository (Interface)          │
│  LensRepositoryImpl                  │
│  Room Database / DAO                 │
│  Prepopulated DB (assets)            │
└─────────────────────────────────────┘
```

### 3.2 技术选型

| 技术项 | 选型 | 说明 |
|--------|------|------|
| 语言 | Kotlin 1.9+ | Google 官方推荐 |
| UI 框架 | Jetpack Compose + Material 3 | 声明式 UI，开发效率高 |
| 架构组件 | ViewModel + StateFlow | MVVM 状态管理 |
| 数据库 | Room | SQLite 封装，支持 Flow 响应式查询 |
| 导航 | Compose Navigation | 单 Activity 架构 |
| 依赖注入 | Hilt | 官方 DI 方案 |
| 异步 | Kotlin Coroutines + Flow | 协程异步处理 |
| 图表 | 自定义 Compose Canvas | 绘制焦距-WD-FOV 关系曲线 |
| 构建 | Gradle KTS + Version Catalog | 现代构建管理 |

### 3.3 模块划分

```
app/
├── data/
│   ├── local/
│   │   ├── AppDatabase.kt          // Room 数据库
│   │   ├── dao/LensDao.kt          // DAO 接口
│   │   ├── entity/LensEntity.kt    // 数据实体
│   │   └── converter/Converters.kt // 类型转换器
│   ├── repository/
│   │   └── LensRepositoryImpl.kt   // 数据仓库实现
│   └── model/
│       └── SensorSize.kt           // 传感器尺寸枚举
├── domain/
│   ├── model/
│   │   └── LensProduct.kt          // 领域模型
│   ├── repository/
│   │   └── LensRepository.kt       // 仓库接口
│   └── usecase/
│       ├── CalculateLensUseCase.kt // 光学计算
│       └── FilterLensesUseCase.kt  // 筛选逻辑
├── ui/
│   ├── calculator/
│   │   ├── CalculatorScreen.kt
│   │   └── CalculatorViewModel.kt
│   ├── selection/
│   │   ├── SelectionScreen.kt
│   │   └── SelectionViewModel.kt
│   ├── detail/
│   │   ├── DetailScreen.kt
│   │   └── DetailViewModel.kt
│   ├── reference/
│   │   └── ReferenceScreen.kt
│   └── theme/
│       ├── Theme.kt
│       ├── Color.kt
│       └── Type.kt
└── di/
    ├── AppModule.kt
    └── DatabaseModule.kt
```

---

## 4. 数据模型设计

### 4.1 数据库实体

```kotlin
// 镜头产品表
@Entity(tableName = "lens_products")
data class LensEntity(
    @PrimaryKey
    val id: Long,                    // 产品ID，对应官网 itemid
    val model: String,               // 型号，如 "MV-LD-25-20M-B"
    val series: String,              // 系列：FA镜头/远心镜头/大靶面镜头/线扫镜头/红外镜头
    val subSeries: String?,          // 子系列，如 "2000万 1.1″ B系列"
    val focalLength: Double?,        // 焦距 mm（定焦填写，变焦可为null）
    val focalLengthMin: Double?,     // 变焦镜头最小焦距
    val focalLengthMax: Double?,     // 变焦镜头最大焦距
    val sensorSize: String,          // 靶面尺寸描述，如 "2/3″"
    val sensorWidth: Double,         // 靶面物理宽度 mm
    val sensorHeight: Double,        // 靶面物理高度 mm
    val sensorDiagonal: Double,      // 靶面对角线 mm
    val mount: String,              // 接口：C-Mount/F-Mount/M58×0.75/M42/V-Mount
    val resolutionDesc: String,      // 像素描述，如 "2000万"
    val workingDistanceMin: Double,  // 最小工作距离 mm
    val workingDistanceMax: Double?, // 最大工作距离 mm（无穷远为null）
    val magnification: Double?,      // 固定放大倍率（远心镜头/定倍镜头）
    val magnificationMin: Double?,   // 变倍最小
    val magnificationMax: Double?,   // 变倍最大
    val distortion: String,          // 畸变率，如 "<0.04%"
    val aperture: String,            // 光圈范围，如 "F1.4~16"
    val apertureFixed: String?,      // 光圈类型：手动/固定
    val backFocalLength: Double?,    // 后焦距 mm
    val flangeDistance: Double?,     // 法兰距 mm
    val filterThread: String?,       // 滤镜螺纹，如 "M35.5×0.5"
    val dimensions: String,          // 外形尺寸，如 "φ38×53.9mm"
    val weight: String?,             // 重量
    val imageUrl: String?,           // 产品图片URL
    val productUrl: String?          // 官网产品详情页URL
)

// 传感器尺寸参照表
@Entity(tableName = "sensor_sizes")
data class SensorSizeEntity(
    @PrimaryKey
    val spec: String,                // 规格名，如 "2/3″"
    val width: Double,               // 物理宽度 mm
    val height: Double,              // 物理高度 mm
    val diagonal: Double,            // 对角线 mm
    val aspectRatio: String          // 宽高比，如 "4:3"
)

// 收藏表
@Entity(
    tableName = "favorites",
    foreignKeys = [ForeignKey(
        entity = LensEntity::class,
        parentColumns = ["id"],
        childColumns = ["lensId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("lensId")]
)
data class FavoriteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val lensId: Long,
    val createdAt: Long = System.currentTimeMillis()
)
```

### 4.2 领域模型

```kotlin
// 镜头产品（简化后的领域模型）
data class LensProduct(
    val id: Long,
    val model: String,
    val series: String,
    val subSeries: String?,
    val focalLength: String,         // 格式化后的焦距，如 "25mm" 或 "12-36mm"
    val focalLengthValue: Double?,   // 用于排序/筛选的单值
    val sensorSize: String,
    val sensorWidth: Double,
    val sensorHeight: Double,
    val mount: String,
    val resolutionDesc: String,
    val workingDistanceMin: Double,
    val workingDistanceMax: Double?,
    val workingDistanceRange: String, // 格式化 "0.3m ~ ∞"
    val magnification: String?,
    val distortion: String,
    val aperture: String,
    val backFocalLength: Double?,
    val flangeDistance: Double?,
    val filterThread: String?,
    val dimensions: String,
    val weight: String?,
    val imageUrl: String?,
    val productUrl: String?,
    val isFavorite: Boolean
)
```

---

## 5. 核心算法

### 5.1 光学计算公式

```kotlin
/**
 * 镜头选型计算器
 * 
 * 公式说明：
 *   f  = WD × S / FOV        — 求焦距
 *   WD = f × FOV / S         — 求工作距离
 *   FOV = WD × S / f         — 求视野
 *   M  = S / FOV             — 求光学倍率
 *
 * 其中：
 *   f   = 焦距 (mm)
 *   WD  = 工作距离 (mm)
 *   S   = 传感器靶面尺寸 (mm)，使用宽或高之一
 *   FOV = 视野范围 (mm)，与 S 对应方向
 *   M   = 光学放大倍率
 */
object LensCalculator {

    /**
     * 根据工作距离和视野计算所需焦距
     */
    fun calcFocalLength(
        workingDistanceMm: Double,
        fieldOfViewMm: Double,
        sensorSizeMm: Double
    ): Double {
        require(workingDistanceMm > 0) { "工作距离必须大于 0" }
        require(fieldOfViewMm > 0) { "视野必须大于 0" }
        require(sensorSizeMm > 0) { "传感器尺寸必须大于 0" }
        return workingDistanceMm * sensorSizeMm / fieldOfViewMm
    }

    /**
     * 根据焦距和视野计算工作距离
     */
    fun calcWorkingDistance(
        focalLengthMm: Double,
        fieldOfViewMm: Double,
        sensorSizeMm: Double
    ): Double {
        require(focalLengthMm > 0) { "焦距必须大于 0" }
        return focalLengthMm * fieldOfViewMm / sensorSizeMm
    }

    /**
     * 根据焦距和工作距离计算视野
     */
    fun calcFieldOfView(
        focalLengthMm: Double,
        workingDistanceMm: Double,
        sensorSizeMm: Double
    ): Double {
        require(focalLengthMm > 0) { "焦距必须大于 0" }
        return workingDistanceMm * sensorSizeMm / focalLengthMm
    }

    /**
     * 计算光学放大倍率
     */
    fun calcMagnification(
        sensorSizeMm: Double,
        fieldOfViewMm: Double
    ): Double {
        require(fieldOfViewMm > 0) { "视野必须大于 0" }
        return sensorSizeMm / fieldOfViewMm
    }

    /**
     * 计算像素精度（每个像素对应的物理尺寸）
     */
    fun calcPixelPrecision(
        fieldOfViewMm: Double,
        pixelCount: Int
    ): Double {
        require(pixelCount > 0) { "像素数必须大于 0" }
        return fieldOfViewMm / pixelCount
    }
}
```

### 5.2 传感器靶面尺寸参考数据

```kotlin
val SENSOR_SIZE_TABLE = listOf(
    SensorSize("1.1″",  12.0, 12.0, 17.0, "1:1"),
    SensorSize("1″",    12.7,  9.6, 16.0, "4:3"),
    SensorSize("4/3″",  18.0, 13.5, 22.5, "4:3"),
    SensorSize("2/3″",   8.8,  6.6, 11.0, "4:3"),
    SensorSize("1/1.8″", 7.2,  5.4,  9.0, "4:3"),
    SensorSize("1/2″",   6.4,  4.8,  8.0, "4:3"),
    SensorSize("1/2.5″", 5.8,  4.3,  7.2, "4:3"),
    SensorSize("1/3″",   4.8,  3.6,  6.0, "4:3"),
    SensorSize("1/4″",   3.6,  2.7,  4.5, "4:3"),
    SensorSize("35mm Full Frame", 36.0, 24.0, 43.3, "3:2"),
    SensorSize("APS-C",  22.3, 14.9, 26.8, "3:2"),
)
```

### 5.3 智能推荐算法

```kotlin
/**
 * 根据计算结果智能推荐匹配镜头
 * 
 * 推荐策略：
 * 1. 计算出的目标焦距 → 匹配最接近焦距的镜头（±20% 容差内优先）
 * 2. 靶面尺寸必须 ≥ 相机传感器尺寸（否则出现暗角）
 * 3. 工作距离必须在镜头允许范围内
 * 4. 接口必须匹配
 * 5. 综合评分排序：焦距匹配度 + 靶面匹配度 + 工作距离匹配度
 */
fun recommendLenses(
    targetFocalLength: Double?,
    targetWorkingDistance: Double?,
    mountedSensorSize: String,
    mountedMount: String?,
    allLenses: List<LensProduct>
): List<LensMatch> {
    // ... 匹配逻辑
}

data class LensMatch(
    val lens: LensProduct,
    val score: Double,              // 综合匹配分 0~100
    val focalMatch: Double,         // 焦距匹配度
    val sensorMatch: Boolean,       // 靶面是否够大
    val wdMatch: Boolean            // 工作距离是否在范围内
)
```

---

## 6. UI 设计

### 6.1 页面结构

App 采用底部导航栏（Bottom Navigation Bar）的三页面结构：

| 导航项 | 图标 | 页面 | 功能 |
|--------|------|------|------|
| 计算器 | Calculate | CalculatorScreen | 光学参数计算 |
| 选型 | Search | SelectionScreen | 产品筛选与浏览 |
| 参考 | Info | ReferenceScreen | 靶面尺寸表 + 知识库 |

### 6.2 计算器页

```
┌──────────────────────────────────┐
│  镜头参数计算器                    │
├──────────────────────────────────┤
│  [求焦距] [求工作距离] [求视野]     │  ← 模式切换 Tab
├──────────────────────────────────┤
│  传感器靶面: [2/3″       ▼]       │  ← 下拉选择
│  分辨率:     [500万像素   ▼]       │
├──────────────────────────────────┤
│  ┌ 工作距离 ──────────────────┐   │
│  │  300        mm            │   │  ← 数值输入
│  └───────────────────────────┘   │
│  ┌ 视野 (水平) ───────────────┐   │
│  │  200        mm            │   │
│  └───────────────────────────┘   │
├──────────────────────────────────┤
│         ┌──────────┐             │
│         │  计 算   │             │  ← 计算按钮
│         └──────────┘             │
├──────────────────────────────────┤
│  ┌── 计算结果 ────────────────┐   │
│  │  推荐焦距: 16.5 mm         │   │
│  │  光学倍率: 0.044x          │   │
│  │  像素精度: 0.08 mm/pixel   │   │
│  │                           │   │
│  │  [查看匹配镜头 →]          │   │
│  └───────────────────────────┘   │
└──────────────────────────────────┘
```

### 6.3 选型页

```
┌──────────────────────────────────┐
│  [🔍 搜索镜头型号...]             │
├──────────────────────────────────┤
│  筛选条件                [重置]   │
│  ┌ 镜头系列 ─────────────────┐   │
│  │ ☑ FA镜头  ☐ 远心镜头      │   │  ← Chip 多选
│  │ ☐ 大靶面  ☐ 线扫  ☐ 红外  │   │
│  └───────────────────────────┘   │
│  ┌ 焦距范围 ─────────────────┐   │
│  │ 8mm  ●────────○  100mm   │   │  ← Range Slider
│  │      当前: 8 ~ 50 mm      │   │
│  └───────────────────────────┘   │
│  ┌ 靶面尺寸 ─────────────────┐   │
│  │ ☑ 2/3″  ☑ 1″  ☐ 1.1″    │   │  ← FlowRow Chip
│  │ ☐ 4/3″  ☐ φ43  ☐ φ64    │   │
│  └───────────────────────────┘   │
│  ┌ 接口 ─────────────────────┐   │
│  │ ☑ C口  ☐ F口  ☐ M58     │   │
│  └───────────────────────────┘   │
├──────────────────────────────────┤
│  匹配结果 (23 款)                 │
│  ┌──────────────────────────┐   │
│  │ MV-LD-25-20M-B           │   │  ← 产品卡片
│  │ 焦距: 25mm | 靶面: 1.1″  │   │
│  │ 接口: C口 | 最小物距:0.3m│   │
│  │ FA镜头-2000万 1.1″ B系列  │   │
│  └──────────────────────────┘   │
│  ┌──────────────────────────┐   │
│  │ MV-LD-35-20M-B           │   │
│  │ ...                      │   │
│  └──────────────────────────┘   │
└──────────────────────────────────┘
```

### 6.4 详情页

```
┌──────────────────────────────────┐
│  ← 返回    镜头详情      ☆ 收藏  │
├──────────────────────────────────┤
│        ┌──────────────┐          │
│        │   产品图片    │          │
│        └──────────────┘          │
├──────────────────────────────────┤
│  MV-LD-25-20M-B                  │
│  FA镜头-2000万像素 1.1″ B系列     │
├──────────────────────────────────┤
│  规格参数                         │
│  ┌──────────┬───────────────┐   │
│  │ 焦距     │ 25mm          │   │
│  │ 靶面尺寸 │ 1.1″          │   │
│  │ 接口     │ C-Mount       │   │
│  │ 光圈     │ F2.8 ~ 22     │   │
│  │ 最小物距 │ 0.1m          │   │
│  │ 畸变率   │ <0.1%         │   │
│  │ 后焦距   │ 17.526mm      │   │
│  │ 滤镜螺纹 │ M35.5×0.5     │   │
│  │ 外形尺寸 │ φ37×76.6mm    │   │
│  └──────────┴───────────────┘   │
├──────────────────────────────────┤
│  [在官网查看]                     │
└──────────────────────────────────┘
```

### 6.5 参考页

```
┌──────────────────────────────────┐
│  传感器靶面尺寸参考                │
├──────────────────────────────────┤
│  ┌────────┬────────┬────────┬──┐ │
│  │ 规格   │ 宽(mm) │ 高(mm) │对│ │
│  ├────────┼────────┼────────┼──┤ │
│  │ 1.1″   │ 12.00  │ 12.00  │17│ │
│  │ 1″     │ 12.70  │  9.60  │16│ │
│  │ 4/3″   │ 18.00  │ 13.50  │23│ │
│  │ 2/3″   │  8.80  │  6.60  │11│ │
│  │ 1/1.8″ │  7.20  │  5.40  │ 9│ │
│  │ 1/2″   │  6.40  │  4.80  │ 8│ │
│  │ 1/3″   │  4.80  │  3.60  │ 6│ │
│  └────────┴────────┴────────┴──┘ │
├──────────────────────────────────┤
│  光学公式速查                     │
│  f = WD × S / FOV               │
│  WD = f × FOV / S               │
│  FOV = WD × S / f               │
│  M = S / FOV                    │
│                                  │
│  f: 焦距(mm)  WD: 工作距离(mm)    │
│  S: 靶面(mm)  FOV: 视野(mm)      │
│  M: 光学倍率                      │
└──────────────────────────────────┘
```

---

## 7. 数据库设计

### 7.1 Room Database

```kotlin
@Database(
    entities = [
        LensEntity::class,
        SensorSizeEntity::class,
        FavoriteEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun lensDao(): LensDao
    abstract fun sensorSizeDao(): SensorSizeDao
    abstract fun favoriteDao(): FavoriteDao
}
```

### 7.2 DAO 接口

```kotlin
@Dao
interface LensDao {
    // 根据多条件筛选镜头
    @Query("""
        SELECT * FROM lens_products 
        WHERE (:series IS NULL OR series IN (:series))
        AND (:mount IS NULL OR mount IN (:mount))
        AND (:focalMin IS NULL OR focalLength >= :focalMin)
        AND (:focalMax IS NULL OR focalLength <= :focalMax)
        AND (:wdMin IS NULL OR workingDistanceMin <= :wdMin)
        AND (:sensorWidth IS NULL OR sensorWidth >= :sensorWidth)
        AND (:sensorHeight IS NULL OR sensorHeight >= :sensorHeight)
        ORDER BY focalLength ASC
    """)
    fun filterLenses(
        series: List<String>?,
        mount: List<String>?,
        focalMin: Double?,
        focalMax: Double?,
        wdMin: Double?,
        sensorWidth: Double?,
        sensorHeight: Double?
    ): Flow<List<LensEntity>>

    // 根据ID获取镜头详情
    @Query("SELECT * FROM lens_products WHERE id = :id")
    fun getLensById(id: Long): Flow<LensEntity?>

    // 搜索镜头型号
    @Query("SELECT * FROM lens_products WHERE model LIKE '%' || :query || '%'")
    fun searchLenses(query: String): Flow<List<LensEntity>>

    // 获取所有镜头系列
    @Query("SELECT DISTINCT series FROM lens_products ORDER BY series")
    fun getAllSeries(): Flow<List<String>>

    // 获取所有接口类型
    @Query("SELECT DISTINCT mount FROM lens_products ORDER BY mount")
    fun getAllMounts(): Flow<List<String>>

    // 获取焦距范围
    @Query("SELECT MIN(focalLength), MAX(focalLength) FROM lens_products WHERE focalLength IS NOT NULL")
    fun getFocalLengthRange(): Flow<Pair<Double?, Double?>>

    // 获取所有镜头（用于数据导出/缓存）
    @Query("SELECT * FROM lens_products")
    suspend fun getAllLenses(): List<LensEntity>
}
```

### 7.3 预置数据策略

数据通过 Room 的 `createFromAsset()` 方式在首次启动时从预置的 SQLite 数据库文件加载：

```kotlin
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "lens_selection.db"
        )
        .createFromAsset("databases/lens_selection.db")  // 预置 DB
        .fallbackToDestructiveMigration()                  // 升级策略
        .build()
    }
}
```

预置数据库通过 Python 脚本从官网数据抓取并生成 SQLite 文件，放入  
`app/src/main/assets/databases/`。

---

## 8. 核心交互流程

### 8.1 参数计算 → 选型推荐 流程

```
用户输入传感器靶面 → 选择传感器规格
用户输入工作距离
用户输入视野要求
        ↓
[计算] 按钮
        ↓
计算焦距 f = WD × S / FOV
计算光学倍率 M = S / FOV
        ↓
显示计算结果
        ↓
[查看匹配镜头]
        ↓
自动跳转选型页 → 携带：
  - targetFocalLength (推荐焦距)
  - sensorWidth / sensorHeight (传感器尺寸)
  - targetWorkingDistance (工作距离)
        ↓
展示智能推荐排序后的镜头列表
```

### 8.2 筛选选型流程

```
用户进入选型页
        ↓
选择筛选条件（任意组合）：
  - 镜头系列（FA/远心/大靶面/线扫/红外）
  - 焦距范围（滑块）
  - 靶面尺寸（Chip 多选）
  - 接口类型（Chip 多选）
  - 工作距离范围（滑块）
        ↓
实时 Flow → Room 查询 → UI 更新
        ↓
展示匹配镜头卡片列表
        ↓
点击卡片 → 进入详情页
```

---

## 9. 项目目录结构

```
LensSelection/
├── app/
│   ├── build.gradle.kts
│   ├── src/
│   │   ├── main/
│   │   │   ├── AndroidManifest.xml
│   │   │   ├── assets/
│   │   │   │   └── databases/
│   │   │   │       └── lens_selection.db     # 预置数据库
│   │   │   ├── java/com/mindvision/lensapp/
│   │   │   │   ├── LensApp.kt                # Application
│   │   │   │   ├── MainActivity.kt           # 单 Activity
│   │   │   │   ├── di/
│   │   │   │   │   ├── AppModule.kt
│   │   │   │   │   └── DatabaseModule.kt
│   │   │   │   ├── data/
│   │   │   │   │   ├── local/
│   │   │   │   │   │   ├── AppDatabase.kt
│   │   │   │   │   │   ├── dao/
│   │   │   │   │   │   │   ├── LensDao.kt
│   │   │   │   │   │   │   ├── SensorSizeDao.kt
│   │   │   │   │   │   │   └── FavoriteDao.kt
│   │   │   │   │   │   ├── entity/
│   │   │   │   │   │   │   ├── LensEntity.kt
│   │   │   │   │   │   │   ├── SensorSizeEntity.kt
│   │   │   │   │   │   │   └── FavoriteEntity.kt
│   │   │   │   │   │   └── converter/
│   │   │   │   │   │       └── Converters.kt
│   │   │   │   │   └── repository/
│   │   │   │   │       └── LensRepositoryImpl.kt
│   │   │   │   ├── domain/
│   │   │   │   │   ├── model/
│   │   │   │   │   │   ├── LensProduct.kt
│   │   │   │   │   │   ├── SensorSize.kt
│   │   │   │   │   │   └── LensMatch.kt
│   │   │   │   │   ├── repository/
│   │   │   │   │   │   └── LensRepository.kt
│   │   │   │   │   └── usecase/
│   │   │   │   │       ├── CalculateLensUseCase.kt
│   │   │   │   │       ├── FilterLensesUseCase.kt
│   │   │   │   │       └── GetLensDetailUseCase.kt
│   │   │   │   └── ui/
│   │   │   │       ├── navigation/
│   │   │   │       │   └── AppNavigation.kt
│   │   │   │       ├── calculator/
│   │   │   │       │   ├── CalculatorScreen.kt
│   │   │   │       │   └── CalculatorViewModel.kt
│   │   │   │       ├── selection/
│   │   │   │       │   ├── SelectionScreen.kt
│   │   │   │       │   └── SelectionViewModel.kt
│   │   │   │       ├── detail/
│   │   │   │       │   ├── DetailScreen.kt
│   │   │   │       │   └── DetailViewModel.kt
│   │   │   │       ├── reference/
│   │   │   │       │   └── ReferenceScreen.kt
│   │   │   │       ├── components/
│   │   │   │       │   ├── LensCard.kt
│   │   │   │       │   ├── FilterChip.kt
│   │   │   │       │   ├── RangeSlider.kt
│   │   │   │       │   └── ResultCard.kt
│   │   │   │       └── theme/
│   │   │   │           ├── Theme.kt
│   │   │   │           ├── Color.kt
│   │   │   │           └── Type.kt
│   │   │   └── res/
│   │   │       ├── values/
│   │   │       │   ├── strings.xml
│   │   │       │   └── themes.xml
│   │   │       └── drawable/
│   └── ...
├── build.gradle.kts                    # 根构建文件
├── settings.gradle.kts
└── gradle/
    └── libs.versions.toml              # Version Catalog
```

---

## 10. 开发计划

### Phase 1 — MVP（2 周）

| 任务 | 内容 | 预计工时 |
|------|------|---------|
| 数据准备 | 抓取官网镜头数据，构建预置 SQLite DB | 2d |
| 项目搭建 | Kotlin + Compose + Room + Hilt 基础设施 | 2d |
| 数据层 | Entity / DAO / Repository 实现 | 2d |
| 选型页 | 筛选条件 UI + Room 查询 + 产品列表 | 3d |
| 计算器 | 三种计算模式 UI + 光学公式实现 | 2d |
| 详情页 | 镜头详情展示 | 1d |

### Phase 2 — 增强（1 周）

| 任务 | 内容 | 预计工时 |
|------|------|---------|
| 智能推荐 | 计算结果 → 自动匹配推荐镜头 | 2d |
| 收藏功能 | 产品收藏/取消收藏 | 1d |
| 参考页 | 靶面尺寸表 + 光学公式速查 | 1d |
| 搜索 | 型号搜索 | 1d |

### Phase 3 — 完善（1 周）

| 任务 | 内容 | 预计工时 |
|------|------|---------|
| UI 优化 | 动画、空状态、加载状态、错误处理 | 2d |
| 图表 | Compose Canvas 焦距-WD-FOV 关系图 | 2d |
| 测试 | 单元测试 + UI 测试 | 2d |
| 发布 | 打包、签名、内部发布 | 1d |

---

## 11. 关键依赖

```toml
# gradle/libs.versions.toml
[versions]
kotlin = "1.9.22"
compose-bom = "2024.02.00"
room = "2.6.1"
hilt = "2.50"
navigation = "2.7.7"
lifecycle = "2.7.0"
coroutines = "1.8.0"

[libraries]
# Compose
compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "compose-bom" }
compose-material3 = { group = "androidx.compose.material3", name = "material3" }
compose-ui-tooling = { group = "androidx.compose.ui", name = "ui-tooling" }
compose-navigation = { group = "androidx.navigation", name = "navigation-compose", version.ref = "navigation" }

# Room
room-runtime = { group = "androidx.room", name = "room-runtime", version.ref = "room" }
room-ktx = { group = "androidx.room", name = "room-ktx", version.ref = "room" }
room-compiler = { group = "androidx.room", name = "room-compiler", version.ref = "room" }

# Hilt
hilt-android = { group = "com.google.dagger", name = "hilt-android", version.ref = "hilt" }
hilt-compiler = { group = "com.google.dagger", name = "hilt-compiler", version.ref = "hilt" }
hilt-navigation-compose = { group = "androidx.hilt", name = "hilt-navigation-compose", version = "1.1.0" }

# Lifecycle
lifecycle-viewmodel-compose = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-compose", version.ref = "lifecycle" }
lifecycle-runtime-compose = { group = "androidx.lifecycle", name = "lifecycle-runtime-compose", version.ref = "lifecycle" }

# Coroutines
coroutines-android = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-android", version.ref = "coroutines" }
```

---

## 12. 产品数据来源

### 12.1 官网数据页面

| 页面 | URL | 内容 |
|------|-----|------|
| 镜头选型主页 | `mindvision.com.cn/lectotype` | 选型筛选入口 |
| FA镜头列表 | `mindvision.com.cn/cpzx/index_7.aspx?lcid=xxx` | FA镜头各系列 |
| 大靶面镜头 | `mindvision.com.cn/cpzx/index_7.aspx?lcid=196` | 29MP系列 |
| 线扫镜头 | `mindvision.com.cn/cpzx/index_7.aspx?lcid=197` | 8K系列 |
| 远心镜头 | `mindvision.com.cn/cpzx/index_7.aspx?lcid=40` | 65/110/150mm物距 |
| 产品详情 | `mindvision.com.cn/cpzx/info_7.aspx?itemid=xxx` | 单品完整参数 |

### 12.2 数据更新策略

- **初期**：Python 脚本批量爬取官网数据 → 生成 SQLite DB → 打包进 APK
- **中期**：App 内检查 JSON 数据版本 → 提示下载更新包
- **远期**：对接官网 API（如果提供）实现实时数据同步

---

## 13. 附录

### A. 镜头型号命名规则

```
MV - LD - 25 - 20M - B
│    │    │     │     └── 版本代号 (A/B/C)
│    │    │     └─────── 像素/系列 (5M=500万, 20M=2000万)
│    │    └───────────── 焦距 mm
│    └────────────────── 系列代码:
│                         LD = FA定焦镜头
│                         LS = 线扫镜头
│                         MF = 大靶面镜头
│                         YD = 远心镜头
│                         IR = 红外镜头
│                         LB = 变焦镜头
└─────────────────────── 品牌前缀: MindVision
```

### B. 接口类型与后焦距对照

| 接口 | 后焦距/法兰距 | 常见系列 |
|------|-------------|---------|
| C-Mount | 17.526mm | FA镜头全系列 |
| CS-Mount | 12.5mm | 部分小靶面镜头 |
| F-Mount | 46.5mm | 大靶面/线扫系列 |
| M58×0.75 | 12mm | 线扫8K系列 |
| M42×1 | 45.5mm | 部分大靶面 |
| V-Mount | 可变 | 线扫镜头 |

### C. FA镜头像素系列速查

| 系列代号 | 像素 | 靶面 | 典型型号 |
|---------|------|------|---------|
| 5M-C | 500万 | 2/3″ | MV-LD-8~75-5M-C |
| 3M-A | 300万 | 2/3″ | MV-LD-8-3M-A |
| 10M-B | 1000万 | 2/3″ | MV-LD-16-10M-B |
| 12M-JT05 | 1200万 | 1/1.7″ | MV-LD-8-12M-JT05 |
| 20M-A | 2000万 | 4/3″ | MV-LD-25~50-20M-A |
| 20M-B | 2000万 | 1.1″ | MV-LD-12~50-20M-B |
