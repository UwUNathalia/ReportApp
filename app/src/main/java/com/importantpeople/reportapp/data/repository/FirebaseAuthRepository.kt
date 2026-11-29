package com.importantpeople.reportapp.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.importantpeople.reportapp.data.remote.FirestoreCollections
import kotlinx.coroutines.tasks.await

/** Autenticación con Firebase Authentication (correo y contraseña). */
class FirebaseAuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : AuthRepository {

    override fun isLoggedIn(): Boolean = auth.currentUser != null
    override fun currentUserId(): String? = auth.currentUser?.uid
    override fun currentUserName(): String? = auth.currentUser?.displayName
    override fun currentUserEmail(): String? = auth.currentUser?.email

    override suspend fun login(email: String, password: String): Result<Unit> = runCatching {
        auth.signInWithEmailAndPassword(email, password).await()
        Unit
    }

    override suspend fun register(name: String, email: String, password: String): Result<Unit> =
        runCatching {
            val user = auth.createUserWithEmailAndPassword(email, password).await().user
                ?: error("User not created")

            val profileUpdate = UserProfileChangeRequest.Builder().setDisplayName(name).build()
            user.updateProfile(profileUpdate).await()

            // Documento público del usuario (nombre y puntos, sin el correo)
            db.collection(FirestoreCollections.USERS).document(user.uid)
                .set(mapOf("name" to name, "points" to 0, "reportsCount" to 0))
                .await()
            Unit
        }

    override fun logout() = auth.signOut()
}
