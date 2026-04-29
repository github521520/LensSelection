package com.mindvision.lensapp.domain.model

/**
 * 领域模型：用于 UI 层展示的镜头产品。
 * 相较于数据库 Entity，这里已把数值字段格式化为可直接显示的字符串。
 */
data class LensProduct(
    val id: Long,
    val model: String,
    val series: String,
    val subSeries: String?,
    val focalLength: String,
    val focalLengthValue: Double?,
    val sensorSize: String,
    val sensorWidth: Double,
    val sensorHeight: Double,
    val sensorDiagonal: Double,
    val mount: String,
    val resolutionDesc: String,
    val workingDistanceMin: Double,
    val workingDistanceMax: Double?,
    val workingDistanceRange: String,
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
    val isFavorite: Boolean = false
)
