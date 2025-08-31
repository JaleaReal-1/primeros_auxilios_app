package com.example.firstaid.guide.data


import androidx.room.*

@Dao
interface ContentDao {
    @Insert
    suspend fun insert(content: ContentEntity): Long
    @Query("SELECT * FROM contents WHERE categoryId = :categoryId")
    suspend fun getByCategory(categoryId: Int): List<ContentEntity>
    @Update
    suspend fun update(content: ContentEntity)
    @Delete
    suspend fun delete(content: ContentEntity)
}

