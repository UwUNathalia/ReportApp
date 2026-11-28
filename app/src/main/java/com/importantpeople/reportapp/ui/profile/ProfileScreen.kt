package com.importantpeople.reportapp.ui.profile

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.importantpeople.reportapp.R
import com.importantpeople.reportapp.data.model.Rewards
import com.importantpeople.reportapp.ui.components.EmptyState

/** Pestaña "Perfil y recompensas": puntos, nivel, insignias y ranking. */
@Composable
fun ProfileScreen(viewModel: ProfileViewModel = viewModel()) {
    LaunchedEffect(Unit) { viewModel.load() }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val profile = state.profile

    when {
        state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }

        profile == null -> EmptyState(
            icon = Icons.Filled.Person,
            title = stringResource(R.string.profile_placeholder)
        )

        else -> ProfileContent(
            name = profile.name,
            email = profile.email,
            initials = profile.initials,
            points = profile.points,
            reportsCount = profile.reportsCount,
            level = profile.level,
            levelProgress = profile.levelProgress,
            pointsToNextLevel = Rewards.pointsToNextLevel(profile.points),
            badges = state.badges,
            leaderboard = state.leaderboard
        )
    }
}
