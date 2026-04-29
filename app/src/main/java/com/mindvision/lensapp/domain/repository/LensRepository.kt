package com.mindvision.lensapp.domain.repository

import com.mindvision.lensapp.domain.model.LensProduct
import com.mindvision.lensapp.domain.model.SensorSize
import kotlinx.coroutines.flow.Flow

interface LensRepository {

    fun filterLenses(
        series: List<String>,
        mounts: List<String>,
        sensorSizes: List<String>,
        focalMin: Double?,
        focalMax: Double?,
        workingDistance: Double?,
        query: String
    ): Flow<List<LensProduct>>

    fun getLensById(id: Long): Flow<LensProduct?>

    fun getAllSeries(): Flow<List<String>>

    fun getAllMounts(): Flow<List<String>>

    fun getAllSensorSizes(): Flow<List<String>>

    fun getAllSensors(): Flow<List<SensorSize>>

    suspend fun getAllLenses(): List<LensProduct>

    suspend fun toggleFavorite(lensId: Long)

    fun isFavorite(lensId: Long): Flow<Boolean>
}
