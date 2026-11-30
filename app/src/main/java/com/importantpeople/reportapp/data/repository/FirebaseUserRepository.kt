package com.importantpeople.reportapp.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.importantpeople.reportapp.data.model.UserProfile
import com.importantpeople.reportapp.data.remote.FirestoreCollections
import com.importantpeople.reportapp.data.remote.toUserProfile
import kotlinx.coroutines.tasks.await

/** Perfil y ranking leídos de la colección "users" de Firestore. */
class FirebaseUserRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : UserRepository {

    private val users = db.collection(FirestoreCollections.USERS)

    override suspend fun getCurrentProfile(): UserProfile? {
        val user = auth.currentUser ?: return null
        val fallback = UserProfile(
            id = user.uid,
            name = user.displayName.orEmpty(),
            email = user.email.orEmpty()
        )
        val snapshot = runCatching { users.document(user.uid).get().await() }.getOrNull()
        if (snapshot == null || !snapshot.exists()) return fallback
        val profile = snapshot.toUserProfile(email = user.email.orEmpty())
        return if (profile.name.isBlank()) profile.copy(name = fallback.name) else profile
    }

    override suspend fun getLeaderboard(limit: Int): List<UserProfile> = runCatching {
        users.orderBy("points", Query.Direction.DESCENDING)
            .limit(limit.toLong())
            .get()
            .await()
            .documents
            .map { it.toUserProfile() }
    }.getOrDefault(emptyList())
}
