package com.example.firstaid.guide.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombres: String,
    val apellidos: String,
    val edad: Int,
    val sexo: String,
    val celular: String,
    val email: String,
    val password: String,
    val createdAt: Long = System.currentTimeMillis()
)