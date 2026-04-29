package com.mindvision.lensapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mindvision.lensapp.data.local.entity.LensEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LensDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(lenses: List<LensEntity>)

    @Query("SELECT COUNT(*) FROM lens_products")
    suspend fun count(): Int

    /**
     * 多条件筛选镜头。所有列表参数为 null 表示不过滤。
     */
    @Query("""
        SELECT * FROM lens_products 
        WHERE (:seriesEmpty = 1 OR series IN (:series))
        AND (:mountEmpty = 1 OR mount IN (:mount))
        AND (:sensorEmpty = 1 OR sensorSize IN (:sensorSizes))
        AND (:focalMin IS NULL OR (focalLength IS NULL OR focalLength >= :focalMin))
        AND (:focalMax IS NULL OR (focalLength IS NULL OR focalLength <= :focalMax))
        AND (:wdMin IS NULL OR workingDistanceMin <= :wdMin)
        AND (:query = '' OR model LIKE '%' || :query || '%' OR subSeries LIKE '%' || :query || '%')
        ORDER BY 
            CASE WHEN focalLength IS NULL THEN 1 ELSE 0 END,
            focalLength ASC
    """)
    fun filterLenses(
        series: List<String>,
        seriesEmpty: Int,
        mount: List<String>,
        mountEmpty: Int,
        sensorSizes: List<String>,
        sensorEmpty: Int,
        focalMin: Double?,
        focalMax: Double?,
        wdMin: Double?,
        query: String
    ): Flow<List<LensEntity>>

    @Query("SELECT * FROM lens_products WHERE id = :id")
    fun getLensById(id: Long): Flow<LensEntity?>

    @Query("SELECT DISTINCT series FROM lens_products ORDER BY series")
    fun getAllSeries(): Flow<List<String>>

    @Query("SELECT DISTINCT mount FROM lens_products ORDER BY mount")
    fun getAllMounts(): Flow<List<String>>

    @Query("SELECT DISTINCT sensorSize FROM lens_products ORDER BY sensorSize")
    fun getAllSensorSizes(): Flow<List<String>>

    @Query("SELECT * FROM lens_products")
    suspend fun getAllLenses(): List<LensEntity>
}
