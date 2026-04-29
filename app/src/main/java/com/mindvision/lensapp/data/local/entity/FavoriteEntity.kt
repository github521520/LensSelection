package com.mindvision.lensapp.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "favorites",
    foreignKeys = [ForeignKey(
        entity = LensEntity::class,
        parentColumns = ["id"],
        childColumns = ["lensId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("lensId", unique = true)]
)
data class FavoriteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val lensId: Long,
    val createdAt: Long = System.currentTimeMillis()
)
