package com.example.firstaid.guide.data


import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [CategoryEntity::class, ContentEntity::class], version = 1)
abstract class FirstAidDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun contentDao(): ContentDao
}
