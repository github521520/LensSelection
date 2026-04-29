package com.mindvision.lensapp.domain.model

/**
 * 智能推荐结果：镜头 + 匹配评分。
 */
data class LensMatch(
    val lens: LensProduct,
    val score: Double,
    val focalMatch: Double,
    val sensorMatch: Boolean,
    val wdMatch: Boolean
)
