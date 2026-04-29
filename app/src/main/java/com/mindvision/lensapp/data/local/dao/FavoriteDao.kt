package com.mindvision.lensapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mindvision.lensapp.data.local.entity.FavoriteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun add(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE lensId = :lensId")
    suspend fun remove(lensId: Long)

    @Query("SELECT lensId FROM favorites")
    fun getFavoriteIds(): Flow<List<Long>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE lensId = :lensId)")
    fun isFavorite(lensId: Long): Flow<Boolean>
}
