package com.example.myfirstapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [PassRecord::class, User::class, StudentAccount::class], version = 9)
abstract class AppDatabase : RoomDatabase() {

    abstract fun passDao(): PassDao
    abstract fun userDao(): UserDao
    abstract fun studentAccountDao(): StudentAccountDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "pass_db"
                )
                    .fallbackToDestructiveMigration() // ✅ prevents crash
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}