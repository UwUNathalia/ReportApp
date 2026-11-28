package com.importantpeople.reportapp.data.repository

import com.importantpeople.reportapp.data.model.Rewards
import com.importantpeople.reportapp.data.model.UserProfile
import kotlinx.coroutines.flow.first

/** Perfil calculado con los reportes en memoria + un ranking de ejemplo. */
class FakeUserRepository(
    private val authRepository: AuthRepository,
    private val reportRepository: ReportRepository
) : UserRepository {

    private val community = listOf(
        UserProfile("u1", "Laura Gómez", points = 180, reportsCount = 18),
        UserProfile("u2", "Andrés Pérez", points = 120, reportsCount = 12),
        UserProfile("u3", "Camila Rojas", points = 90, reportsCount = 9),
        UserProfile("u4", "Julián Martínez", points = 40, reportsCount = 4)
    )

    override suspend fun getCurrentProfile(): UserProfile? {
        val id = authRepository.currentUserId() ?: return null
        val count = reportRepository.observeReports().first().count { it.userId == id }
        return UserProfile(
            id = id,
            name = authRepository.currentUserName().orEmpty(),
            email = authRepository.currentUserEmail().orEmpty(),
            points = count * Rewards.POINTS_PER_REPORT,
            reportsCount = count
        )
    }

    override suspend fun getLeaderboard(limit: Int): List<UserProfile> {
        val me = getCurrentProfile()
        return (community + listOfNotNull(me))
            .sortedByDescending { it.points }
            .take(limit)
    }
}
