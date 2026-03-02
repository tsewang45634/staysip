package com.example.staysip.repository

import com.example.staysip.model.User
import com.example.staysip.utils.Resource
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : AuthRepository {

    override fun registerUser(name: String, email: String, password: String): Flow<Resource<String>> = callbackFlow {
        trySend(Resource.Loading())
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid ?: ""
                val user = User(uid, name, email, "user")
                firestore.collection("users").document(uid).set(user)
                    .addOnSuccessListener {
                        trySend(Resource.Success("Registration Successful"))
                    }
                    .addOnFailureListener {
                        trySend(Resource.Error(it.message ?: "Firestore Error"))
                    }
            }
            .addOnFailureListener {
                trySend(Resource.Error(it.message ?: "Auth Error"))
            }
        awaitClose { }
    }

    override fun loginUser(email: String, password: String): Flow<Resource<User>> = callbackFlow {
        trySend(Resource.Loading())
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid ?: ""
                firestore.collection("users").document(uid).get()
                    .addOnSuccessListener { document ->
                        val user = document.toObject(User::class.java)
                        if (user != null) {
                            trySend(Resource.Success(user))
                        } else {
                            trySend(Resource.Error("User not found"))
                        }
                    }
                    .addOnFailureListener {
                        trySend(Resource.Error(it.message ?: "Firestore Error"))
                    }
            }
            .addOnFailureListener {
                trySend(Resource.Error(it.message ?: "Auth Error"))
            }
        awaitClose { }
    }

    override fun logout() {
        auth.signOut()
    }

    override fun getCurrentUser(): Flow<Resource<User>> = callbackFlow {
        trySend(Resource.Loading())
        val uid = auth.currentUser?.uid
        if (uid != null) {
            firestore.collection("users").document(uid).get()
                .addOnSuccessListener { document ->
                    val user = document.toObject(User::class.java)
                    if (user != null) {
                        trySend(Resource.Success(user))
                    } else {
                        trySend(Resource.Error("User not found"))
                    }
                }
                .addOnFailureListener {
                    trySend(Resource.Error(it.message ?: "Firestore Error"))
                }
        } else {
            trySend(Resource.Error("No user logged in"))
        }
        awaitClose { }
    }
}
