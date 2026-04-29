package com.mindvision.lensapp.data.local

import com.mindvision.lensapp.data.local.entity.LensEntity
import com.mindvision.lensapp.data.local.entity.SensorSizeEntity

/**
 * 内嵌的镜头种子数据。
 *
 * 说明：按文档 §12 "产品数据来源"，正式版本应由 Python 脚本从官网抓取生成
 * 预置 SQLite DB 并通过 Room 的 createFromAsset 加载。此处提供一批典型样本，
 * 供离线开发与演示使用，覆盖文档列出的 5 大系列：
 *   FA 镜头 / 远心镜头 / 大靶面镜头 / 线扫镜头 / 红外镜头
 */
object SeedData {

    val sensorSizes: List<SensorSizeEntity> = listOf(
        SensorSizeEntity("1.1″",            12.0, 12.0, 17.0, "1:1"),
        SensorSizeEntity("1″",              12.7,  9.6, 16.0, "4:3"),
        SensorSizeEntity("4/3″",            18.0, 13.5, 22.5, "4:3"),
        SensorSizeEntity("2/3″",             8.8,  6.6, 11.0, "4:3"),
        SensorSizeEntity("1/1.7″",           7.6,  5.7,  9.5, "4:3"),
        SensorSizeEntity("1/1.8″",           7.2,  5.4,  9.0, "4:3"),
        SensorSizeEntity("1/2″",             6.4,  4.8,  8.0, "4:3"),
        SensorSizeEntity("1/2.5″",           5.8,  4.3,  7.2, "4:3"),
        SensorSizeEntity("1/3″",             4.8,  3.6,  6.0, "4:3"),
        SensorSizeEntity("1/4″",             3.6,  2.7,  4.5, "4:3"),
        SensorSizeEntity("APS-C",           22.3, 14.9, 26.8, "3:2"),
        SensorSizeEntity("35mm Full Frame", 36.0, 24.0, 43.3, "3:2"),
        SensorSizeEntity("φ43mm",           34.4, 26.0, 43.3, "4:3"),
        SensorSizeEntity("φ64mm",           51.2, 38.4, 64.0, "4:3")
    )

    val lenses: List<LensEntity> = listOf(
        // ===== FA 镜头 - 2000万 1.1″ B 系列 =====
        fa(1L,  "MV-LD-12-20M-B", "2000万 1.1″ B系列", 12.0, 0.15),
        fa(2L,  "MV-LD-16-20M-B", "2000万 1.1″ B系列", 16.0, 0.20),
        fa(3L,  "MV-LD-25-20M-B", "2000万 1.1″ B系列", 25.0, 0.30),
        fa(4L,  "MV-LD-35-20M-B", "2000万 1.1″ B系列", 35.0, 0.40),
        fa(5L,  "MV-LD-50-20M-B", "2000万 1.1″ B系列", 50.0, 0.50),

        // ===== FA 镜头 - 500万 2/3″ C 系列 =====
        fa5m(11L, "MV-LD-8-5M-C",  "500万 2/3″ C系列",  8.0,  0.10),
        fa5m(12L, "MV-LD-12-5M-C", "500万 2/3″ C系列", 12.0, 0.10),
        fa5m(13L, "MV-LD-16-5M-C", "500万 2/3″ C系列", 16.0, 0.15),
        fa5m(14L, "MV-LD-25-5M-C", "500万 2/3″ C系列", 25.0, 0.20),
        fa5m(15L, "MV-LD-35-5M-C", "500万 2/3″ C系列", 35.0, 0.30),
        fa5m(16L, "MV-LD-50-5M-C", "500万 2/3″ C系列", 50.0, 0.40),
        fa5m(17L, "MV-LD-75-5M-C", "500万 2/3″ C系列", 75.0, 1.00),

        // ===== 大靶面镜头（F-Mount / φ43） =====
        largeFormat(21L, "MV-LD-MF-28-29M",  28.0),
        largeFormat(22L, "MV-LD-MF-35-29M",  35.0),
        largeFormat(23L, "MV-LD-MF-50-29M",  50.0),
        largeFormat(24L, "MV-LD-MF-85-29M",  85.0),

        // ===== 远心镜头 =====
        telecentric(31L, "MV-LD-YD-065-110",  0.65, 110.0, "2/3″",   8.8,  6.6, 11.0),
        telecentric(32L, "MV-LD-YD-110-110",  1.10, 110.0, "2/3″",   8.8,  6.6, 11.0),
        telecentric(33L, "MV-LD-YD-050-150",  0.50, 150.0, "1″",    12.7,  9.6, 16.0),
        telecentric(34L, "MV-LD-YD-080-150",  0.80, 150.0, "1″",    12.7,  9.6, 16.0),

        // ===== 线扫镜头（M58/F-Mount） =====
        lineScan(41L, "MV-LD-LS-8K-50",  50.0),
        lineScan(42L, "MV-LD-LS-8K-70",  70.0),
        lineScan(43L, "MV-LD-LS-8K-90",  90.0),

        // ===== 红外镜头（IR） =====
        infrared(51L, "MV-LD-IR-25",  25.0),
        infrared(52L, "MV-LD-IR-35",  35.0),
        infrared(53L, "MV-LD-IR-50",  50.0)
    )

    // ---------- FA 1.1″ B 系列模板 ----------
    private fun fa(id: Long, model: String, sub: String, f: Double, minWd: Double) = LensEntity(
        id = id, model = model, series = "FA镜头", subSeries = sub,
        focalLength = f, focalLengthMin = null, focalLengthMax = null,
        sensorSize = "1.1″", sensorWidth = 12.0, sensorHeight = 12.0, sensorDiagonal = 17.0,
        mount = "C-Mount", resolutionDesc = "2000万",
        workingDistanceMin = minWd * 1000, workingDistanceMax = null,
        magnification = null, magnificationMin = null, magnificationMax = null,
        distortion = "<0.1%", aperture = "F2.8~22", apertureFixed = "手动",
        backFocalLength = 17.526, flangeDistance = 17.526,
        filterThread = "M35.5×0.5", dimensions = "φ37×76.6mm", weight = "约 200g",
        imageUrl = null, productUrl = "https://www.mindvision.com.cn/lectotype"
    )

    // ---------- FA 2/3″ 500万 C 系列模板 ----------
    private fun fa5m(id: Long, model: String, sub: String, f: Double, minWd: Double) = LensEntity(
        id = id, model = model, series = "FA镜头", subSeries = sub,
        focalLength = f, focalLengthMin = null, focalLengthMax = null,
        sensorSize = "2/3″", sensorWidth = 8.8, sensorHeight = 6.6, sensorDiagonal = 11.0,
        mount = "C-Mount", resolutionDesc = "500万",
        workingDistanceMin = minWd * 1000, workingDistanceMax = null,
        magnification = null, magnificationMin = null, magnificationMax = null,
        distortion = "<0.2%", aperture = "F1.4~16", apertureFixed = "手动",
        backFocalLength = 17.526, flangeDistance = 17.526,
        filterThread = "M27×0.5", dimensions = "φ29.5×38mm", weight = "约 80g",
        imageUrl = null, productUrl = "https://www.mindvision.com.cn/lectotype"
    )

    // ---------- 大靶面模板（φ43mm 29MP） ----------
    private fun largeFormat(id: Long, model: String, f: Double) = LensEntity(
        id = id, model = model, series = "大靶面镜头", subSeries = "29MP φ43 F-Mount",
        focalLength = f, focalLengthMin = null, focalLengthMax = null,
        sensorSize = "φ43mm", sensorWidth = 34.4, sensorHeight = 26.0, sensorDiagonal = 43.3,
        mount = "F-Mount", resolutionDesc = "2900万",
        workingDistanceMin = 500.0, workingDistanceMax = null,
        magnification = null, magnificationMin = null, magnificationMax = null,
        distortion = "<0.05%", aperture = "F4~22", apertureFixed = "手动",
        backFocalLength = 46.5, flangeDistance = 46.5,
        filterThread = "M62×0.75", dimensions = "φ70×95mm", weight = "约 550g",
        imageUrl = null, productUrl = "https://www.mindvision.com.cn/cpzx/index_7.aspx?lcid=196"
    )

    // ---------- 远心镜头模板 ----------
    private fun telecentric(
        id: Long, model: String, mag: Double, wd: Double,
        sensor: String, sW: Double, sH: Double, sD: Double
    ) = LensEntity(
        id = id, model = model, series = "远心镜头", subSeries = "物距 ${wd.toInt()}mm",
        focalLength = null, focalLengthMin = null, focalLengthMax = null,
        sensorSize = sensor, sensorWidth = sW, sensorHeight = sH, sensorDiagonal = sD,
        mount = "C-Mount", resolutionDesc = "500万",
        workingDistanceMin = wd, workingDistanceMax = wd,
        magnification = mag, magnificationMin = null, magnificationMax = null,
        distortion = "<0.04%", aperture = "F8", apertureFixed = "固定",
        backFocalLength = 17.526, flangeDistance = 17.526,
        filterThread = null, dimensions = "φ38×${(wd + 30).toInt()}mm", weight = "约 350g",
        imageUrl = null, productUrl = "https://www.mindvision.com.cn/cpzx/index_7.aspx?lcid=40"
    )

    // ---------- 线扫镜头模板 ----------
    private fun lineScan(id: Long, model: String, f: Double) = LensEntity(
        id = id, model = model, series = "线扫镜头", subSeries = "8K 线阵",
        focalLength = f, focalLengthMin = null, focalLengthMax = null,
        sensorSize = "φ64mm", sensorWidth = 51.2, sensorHeight = 38.4, sensorDiagonal = 64.0,
        mount = "M58×0.75", resolutionDesc = "8K",
        workingDistanceMin = 800.0, workingDistanceMax = null,
        magnification = null, magnificationMin = null, magnificationMax = null,
        distortion = "<0.05%", aperture = "F5.6~22", apertureFixed = "手动",
        backFocalLength = 12.0, flangeDistance = 12.0,
        filterThread = "M82×0.75", dimensions = "φ90×110mm", weight = "约 900g",
        imageUrl = null, productUrl = "https://www.mindvision.com.cn/cpzx/index_7.aspx?lcid=197"
    )

    // ---------- 红外镜头模板 ----------
    private fun infrared(id: Long, model: String, f: Double) = LensEntity(
        id = id, model = model, series = "红外镜头", subSeries = "SWIR 900-1700nm",
        focalLength = f, focalLengthMin = null, focalLengthMax = null,
        sensorSize = "1/2″", sensorWidth = 6.4, sensorHeight = 4.8, sensorDiagonal = 8.0,
        mount = "C-Mount", resolutionDesc = "130万",
        workingDistanceMin = 200.0, workingDistanceMax = null,
        magnification = null, magnificationMin = null, magnificationMax = null,
        distortion = "<0.3%", aperture = "F2.0~16", apertureFixed = "手动",
        backFocalLength = 17.526, flangeDistance = 17.526,
        filterThread = "M25.5×0.5", dimensions = "φ30×45mm", weight = "约 110g",
        imageUrl = null, productUrl = "https://www.mindvision.com.cn/lectotype"
    )
}
