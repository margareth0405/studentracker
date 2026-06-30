package com.example.myfirstapp.di

import android.content.Context
import com.example.myfirstapp.data.AppDatabase
import com.example.myfirstapp.data.PassDao
import com.example.myfirstapp.data.StudentAccountDao
import com.example.myfirstapp.data.UserDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return AppDatabase.getDatabase(context)
    }

    @Provides
    fun provideUserDao(database: AppDatabase): UserDao {
        return database.userDao()
    }

    @Provides
    fun providePassDao(database: AppDatabase): PassDao {
        return database.passDao()
    }

    @Provides
    fun provideStudentAccountDao(database: AppDatabase): StudentAccountDao {
        return database.studentAccountDao()
    }
}
