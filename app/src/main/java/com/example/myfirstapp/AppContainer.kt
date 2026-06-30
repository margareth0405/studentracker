package com.example.myfirstapp

import android.content.Context
import com.example.myfirstapp.data.AppDatabase
import com.example.myfirstapp.data.repository.AuthRepository
import com.example.myfirstapp.data.repository.AuthRepositoryImpl
import com.example.myfirstapp.data.repository.PassRepository
import com.example.myfirstapp.data.repository.PassRepositoryImpl
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Dependency Container for the app.
 */
interface AppContainer {
    val passRepository: PassRepository
    val authRepository: AuthRepository
}

class AppDataContainer(private val context: Context) : AppContainer {
    private val database: AppDatabase by lazy { AppDatabase.getDatabase(context) }
    private val firebaseAuth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    override val passRepository: PassRepository by lazy {
        PassRepositoryImpl(database.passDao(), firestore)
    }

    override val authRepository: AuthRepository by lazy {
        AuthRepositoryImpl(
            userDao = database.userDao(),
            studentAccountDao = database.studentAccountDao(),
            firebaseAuth = firebaseAuth,
            firestore = firestore
        )
    }
}
