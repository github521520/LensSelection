package com.mindvision.lensapp.domain.model

/**
 * 传感器靶面规格。
 */
data class SensorSize(
    val spec: String,
    val width: Double,
    val height: Double,
    val diagonal: Double,
    val aspectRatio: String
)
