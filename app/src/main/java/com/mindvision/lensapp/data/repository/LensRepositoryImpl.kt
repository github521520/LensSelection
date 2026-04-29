package com.mindvision.lensapp.data.repository

import com.mindvision.lensapp.data.local.dao.FavoriteDao
import com.mindvision.lensapp.data.local.dao.LensDao
import com.mindvision.lensapp.data.local.dao.SensorSizeDao
import com.mindvision.lensapp.data.local.entity.FavoriteEntity
import com.mindvision.lensapp.data.local.entity.LensEntity
import com.mindvision.lensapp.data.local.entity.SensorSizeEntity
import com.mindvision.lensapp.domain.model.LensProduct
import com.mindvision.lensapp.domain.model.SensorSize
import com.mindvision.lensapp.domain.repository.LensRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LensRepositoryImpl @Inject constructor(
    private val lensDao: LensDao,
    private val sensorSizeDao: SensorSizeDao,
    private val favoriteDao: FavoriteDao
) : LensRepository {

    override fun filterLenses(
        series: List<String>,
        mounts: List<String>,
        sensorSizes: List<String>,
        focalMin: Double?,
        focalMax: Double?,
        workingDistance: Double?,
        query: String
    ): Flow<List<LensProduct>> {
        val flow = lensDao.filterLenses(
            series = if (series.isEmpty()) listOf("__none__") else series,
            seriesEmpty = if (series.isEmpty()) 1 else 0,
            mount = if (mounts.isEmpty()) listOf("__none__") else mounts,
            mountEmpty = if (mounts.isEmpty()) 1 else 0,
            sensorSizes = if (sensorSizes.isEmpty()) listOf("__none__") else sensorSizes,
            sensorEmpty = if (sensorSizes.isEmpty()) 1 else 0,
            focalMin = focalMin,
            focalMax = focalMax,
            wdMin = workingDistance,
            query = query.trim()
        )
        return combine(flow, favoriteDao.getFavoriteIds()) { list, favs ->
            val set = favs.toHashSet()
            list.map { it.toDomain(isFavorite = set.contains(it.id)) }
        }
    }

    override fun getLensById(id: Long): Flow<LensProduct?> =
        combine(lensDao.getLensById(id), favoriteDao.isFavorite(id)) { e, fav ->
            e?.toDomain(isFavorite = fav)
        }

    override fun getAllSeries(): Flow<List<String>> = lensDao.getAllSeries()
    override fun getAllMounts(): Flow<List<String>> = lensDao.getAllMounts()
    override fun getAllSensorSizes(): Flow<List<String>> = lensDao.getAllSensorSizes()

    override fun getAllSensors(): Flow<List<SensorSize>> =
        sensorSizeDao.getAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getAllLenses(): List<LensProduct> =
        lensDao.getAllLenses().map { it.toDomain(isFavorite = false) }

    override suspend fun toggleFavorite(lensId: Long) {
        val current = favoriteDao.isFavorite(lensId).first()
        if (current) favoriteDao.remove(lensId)
        else favoriteDao.add(FavoriteEntity(lensId = lensId))
    }

    override fun isFavorite(lensId: Long): Flow<Boolean> = favoriteDao.isFavorite(lensId)
}

// -------- 映射辅助 --------

internal fun LensEntity.toDomain(isFavorite: Boolean): LensProduct {
    val focalText = when {
        focalLengthMin != null && focalLengthMax != null ->
            "${fmt(focalLengthMin)}-${fmt(focalLengthMax)}mm"
        focalLength != null -> "${fmt(focalLength)}mm"
        magnification != null -> "${fmt(magnification)}x (远心)"
        else -> "-"
    }
    val wdRange = buildString {
        append(formatDistance(workingDistanceMin))
        append(" ~ ")
        append(workingDistanceMax?.let { formatDistance(it) } ?: "∞")
    }
    val magText = magnification?.let { "${fmt(it)}x" }
        ?: if (magnificationMin != null && magnificationMax != null)
            "${fmt(magnificationMin)}-${fmt(magnificationMax)}x"
        else null
    return LensProduct(
        id = id,
        model = model,
        series = series,
        subSeries = subSeries,
        focalLength = focalText,
        focalLengthValue = focalLength ?: focalLengthMin,
        sensorSize = sensorSize,
        sensorWidth = sensorWidth,
        sensorHeight = sensorHeight,
        sensorDiagonal = sensorDiagonal,
        mount = mount,
        resolutionDesc = resolutionDesc,
        workingDistanceMin = workingDistanceMin,
        workingDistanceMax = workingDistanceMax,
        workingDistanceRange = wdRange,
        magnification = magText,
        distortion = distortion,
        aperture = aperture,
        backFocalLength = backFocalLength,
        flangeDistance = flangeDistance,
        filterThread = filterThread,
        dimensions = dimensions,
        weight = weight,
        imageUrl = imageUrl,
        productUrl = productUrl,
        isFavorite = isFavorite
    )
}

internal fun SensorSizeEntity.toDomain(): SensorSize =
    SensorSize(spec, width, height, diagonal, aspectRatio)

private fun fmt(d: Double): String =
    if (d % 1.0 == 0.0) d.toInt().toString() else "%.2f".format(d).trimEnd('0').trimEnd('.')

private fun formatDistance(mm: Double): String =
    if (mm >= 1000) "${fmt(mm / 1000.0)}m" else "${fmt(mm)}mm"
