package com.mindvision.lensapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.mindvision.lensapp.data.local.dao.FavoriteDao
import com.mindvision.lensapp.data.local.dao.LensDao
import com.mindvision.lensapp.data.local.dao.SensorSizeDao
import com.mindvision.lensapp.data.local.entity.FavoriteEntity
import com.mindvision.lensapp.data.local.entity.LensEntity
import com.mindvision.lensapp.data.local.entity.SensorSizeEntity

@Database(
    entities = [
        LensEntity::class,
        SensorSizeEntity::class,
        FavoriteEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun lensDao(): LensDao
    abstract fun sensorSizeDao(): SensorSizeDao
    abstract fun favoriteDao(): FavoriteDao
}
