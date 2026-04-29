package com.mindvision.lensapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sensor_sizes")
data class SensorSizeEntity(
    @PrimaryKey
    val spec: String,
    val width: Double,
    val height: Double,
    val diagonal: Double,
    val aspectRatio: String
)
