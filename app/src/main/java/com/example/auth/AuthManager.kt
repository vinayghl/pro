package com.example.auth

import com.example.model.PlayerColor
import com.example.model.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

sealed class AuthState {
    object Loading : AuthState()
    object Unauthenticated : AuthState()
    data class Authenticated(val profile: UserProfile) : AuthState()
}

class AuthManager {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    val authState: Flow<AuthState> = callbackFlow {
        var listener: com.google.firebase.firestore.ListenerRegistration? = null
        
        val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            val user = firebaseAuth.currentUser
            if (user == null) {
                trySend(AuthState.Unauthenticated)
            } else {
                listener?.remove()
                listener = firestore.collection("Users").document(user.uid)
                    .addSnapshotListener { snapshot, error ->
                        if (error != null) {
                            trySend(AuthState.Unauthenticated)
                            return@addSnapshotListener
                        }
                        if (snapshot != null && snapshot.exists()) {
                            val profile = snapshot.toObject(UserProfile::class.java)
                            if (profile != null) {
                                trySend(AuthState.Authenticated(profile))
                            } else {
                                trySend(AuthState.Unauthenticated)
                            }
                        } else {
                            trySend(AuthState.Unauthenticated)
                        }
                    }
            }
        }
        
        auth.addAuthStateListener(authStateListener)
        awaitClose { 
            auth.removeAuthStateListener(authStateListener)
            listener?.remove() 
        }
    }

    suspend fun registerAndLogin(username: String, avatarId: Int, color: PlayerColor): String? {
        return try {
            // Check if username exists
            val existingUsers = firestore.collection("Users")
                .whereEqualTo("username", username)
                .get()
                .await()

            if (!existingUsers.isEmpty) {
                return "Username already exists"
            }

            val authResult = auth.signInAnonymously().await()
            val user = authResult.user ?: return "Anonymous auth failed"
            
            val profile = UserProfile(
                userId = user.uid,
                uid = user.uid,
                username = username,
                avatarId = avatarId,
                color = color,
                coins = 100,
                wins = 0,
                gamesPlayed = 0
            )
            
            firestore.collection("Users").document(user.uid).set(profile).await()
            null
        } catch (e: Exception) {
            android.util.Log.e("AuthManager", "Error in registerAndLogin", e)
            e.message ?: "Unknown error"
        }
    }

    fun logout() {
        auth.signOut()
    }
}
