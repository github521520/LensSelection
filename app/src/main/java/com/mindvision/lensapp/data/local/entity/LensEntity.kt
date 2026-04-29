package com.mindvision.lensapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 镜头产品实体，对应数据库 lens_products 表。
 */
@Entity(tableName = "lens_products")
data class LensEntity(
    @PrimaryKey
    val id: Long,
    val model: String,
    val series: String,
    val subSeries: String?,
    val focalLength: Double?,
    val focalLengthMin: Double?,
    val focalLengthMax: Double?,
    val sensorSize: String,
    val sensorWidth: Double,
    val sensorHeight: Double,
    val sensorDiagonal: Double,
    val mount: String,
    val resolutionDesc: String,
    val workingDistanceMin: Double,
    val workingDistanceMax: Double?,
    val magnification: Double?,
    val magnificationMin: Double?,
    val magnificationMax: Double?,
    val distortion: String,
    val aperture: String,
    val apertureFixed: String?,
    val backFocalLength: Double?,
    val flangeDistance: Double?,
    val filterThread: String?,
    val dimensions: String,
    val weight: String?,
    val imageUrl: String?,
    val productUrl: String?
)
