package com.mindvision.lensapp.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.mindvision.lensapp.data.local.AppDatabase
import com.mindvision.lensapp.data.local.SeedData
import com.mindvision.lensapp.data.local.dao.FavoriteDao
import com.mindvision.lensapp.data.local.dao.LensDao
import com.mindvision.lensapp.data.local.dao.SensorSizeDao
import dagger.Lazy
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
        lensDaoProvider: Lazy<LensDao>,
        sensorDaoProvider: Lazy<SensorSizeDao>
    ): AppDatabase {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "lens_selection.db"
        )
            .addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    // 首次创建数据库后异步写入种子数据。
                    scope.launch {
                        val lensDao = lensDaoProvider.get()
                        val sensorDao = sensorDaoProvider.get()
                        if (sensorDao.count() == 0) sensorDao.insertAll(SeedData.sensorSizes)
                        if (lensDao.count() == 0) lensDao.insertAll(SeedData.lenses)
                    }
                }
            })
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides fun provideLensDao(db: AppDatabase): LensDao = db.lensDao()
    @Provides fun provideSensorSizeDao(db: AppDatabase): SensorSizeDao = db.sensorSizeDao()
    @Provides fun provideFavoriteDao(db: AppDatabase): FavoriteDao = db.favoriteDao()
}
