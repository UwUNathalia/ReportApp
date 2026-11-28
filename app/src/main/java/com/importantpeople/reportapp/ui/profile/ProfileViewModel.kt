package com.importantpeople.reportapp.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.importantpeople.reportapp.data.model.Badge
import com.importantpeople.reportapp.data.model.UserProfile
import com.importantpeople.reportapp.data.repository.UserRepository
import com.importantpeople.reportapp.di.ServiceLocator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val isLoading: Boolean = true,
    val profile: UserProfile? = null,
    /** Cada insignia y si el usuario ya la ganó. */
    val badges: List<Pair<Badge, Boolean>> = emptyList(),
    val leaderboard: List<LeaderRow> = emptyList()
)

class ProfileViewModel(
    private val userRepository: UserRepository = ServiceLocator.userRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    /** Se llama cada vez que se abre la pestaña, para ver los puntos nuevos. */
    fun load() {
        _uiState.update { it.copy(isLoading = it.profile == null) }
        viewModelScope.launch {
            val profile = userRepository.getCurrentProfile()
            val reports = profile?.reportsCount ?: 0
            val leaders = userRepository.getLeaderboard().map { user ->
                LeaderRow(name = user.name, points = user.points, isMe = user.id == profile?.id)
            }
            _uiState.value = ProfileUiState(
                isLoading = false,
                profile = profile,
                badges = Badge.entries.map { it to it.isUnlocked(reports) },
                leaderboard = leaders
            )
        }
    }
}
