package com.importantpeople.reportapp.data.repository

import com.importantpeople.reportapp.data.model.UserProfile

/** Perfil, puntos y ranking de la comunidad. */
interface UserRepository {
    suspend fun getCurrentProfile(): UserProfile?
    suspend fun getLeaderboard(limit: Int = 5): List<UserProfile>
}
