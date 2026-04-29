package com.mindvision.lensapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mindvision.lensapp.data.local.entity.SensorSizeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SensorSizeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<SensorSizeEntity>)

    @Query("SELECT * FROM sensor_sizes ORDER BY diagonal DESC")
    fun getAll(): Flow<List<SensorSizeEntity>>

    @Query("SELECT COUNT(*) FROM sensor_sizes")
    suspend fun count(): Int
}
