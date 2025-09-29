package com.example.firstaid.guide.data

import androidx.room.*

@Dao
interface ContentDao {
    @Insert
    suspend fun insert(content: ContentEntity): Long

    @Query("SELECT * FROM contents WHERE categoryId = :categoryId")
    suspend fun getByCategory(categoryId: Int): List<ContentEntity>

    @Query("SELECT * FROM contents WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): ContentEntity?

    @Query("SELECT * FROM contents LIMIT :limit")
    suspend fun getTop(limit: Int): List<ContentEntity>

    @Update
    suspend fun update(content: ContentEntity)

    @Delete
    suspend fun delete(content: ContentEntity)
}
