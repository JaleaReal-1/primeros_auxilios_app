package com.example.firstaid.guide.data


import androidx.room.*

@Dao
interface CategoryDao {
    @Insert
    suspend fun insert(category: CategoryEntity): Long    // devuelve id
    @Query("SELECT * FROM categories")
    suspend fun getAll(): List<CategoryEntity>
    @Update
    suspend fun update(category: CategoryEntity)
    @Delete
    suspend fun delete(category: CategoryEntity)
}

