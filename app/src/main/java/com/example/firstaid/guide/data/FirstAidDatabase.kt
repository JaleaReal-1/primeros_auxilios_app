package com.example.firstaid.guide.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.firstaid.guide.data.local.dao.ContactDao
import com.example.firstaid.guide.data.local.dao.EmergencyContactDao
import com.example.firstaid.guide.data.local.entity.Contact
import com.example.firstaid.guide.data.local.entity.EmergencyContact

@Database(
    entities = [
        CategoryEntity::class,
        ContentEntity::class,
        UserEntity::class,
        Contact::class ,
        EmergencyContact::class

    ],
    version = 7 // ← Incrementada la versión por el cambio en el esquema
)
abstract class FirstAidDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun contentDao(): ContentDao
    abstract fun userDao(): UserDao
    abstract fun contactDao(): ContactDao  // ← Añadido el DAO de contactos
    abstract fun emergencyContactDao(): EmergencyContactDao // ← NUEVO


    companion object {
        @Volatile
        private var INSTANCE: FirstAidDatabase? = null

        fun getDatabase(context: Context): FirstAidDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FirstAidDatabase::class.java,
                    "firstaid.db"  // ← Mantenemos el mismo nombre de base de datos
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}