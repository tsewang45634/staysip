package com.example.staysip.repository

import com.example.staysip.model.User
import com.example.staysip.utils.Resource
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun registerUser(name: String, email: String, password: String): Flow<Resource<String>>
    fun loginUser(email: String, password: String): Flow<Resource<User>>
    fun logout()
    fun getCurrentUser(): Flow<Resource<User>>
}
