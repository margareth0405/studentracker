package com.example.myfirstapp.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Legacy Network Module. 
 * Most functions removed as the app now uses Firebase/Firestore directly.
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    // API and Retrofit removed to ensure clean Firebase implementation
}
