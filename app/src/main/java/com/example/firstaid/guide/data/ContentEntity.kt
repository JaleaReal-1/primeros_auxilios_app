package com.example.firstaid.guide.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "contents")
data class ContentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val categoryId: Int,
    val title: String,
    val steps: String,
    val imageUrl: String? = null // 👈 ahora es String y opcional
)
