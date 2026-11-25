package com.jobtracker.pro.presentation.screen.applications

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.WorkOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jobtracker.pro.domain.model.ApplicationStatus
import com.jobtracker.pro.presentation.components.EmptyStateView
import com.jobtracker.pro.presentation.components.JobApplicationCard
import com.jobtracker.pro.presentation.components.SearchTopBar
import com.jobtracker.pro.presentation.components.bounceClick

@Composable
fun ApplicationsScreen(
    onApplicationClick: (Long) -> Unit,
    onAddClick: () -> Unit,
    viewModel: ApplicationsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            SearchTopBar(
                title = "Applications",
                isSearchActive = state.isSearchActive,
                searchQuery = state.searchQuery,
                onSearchQueryChange = viewModel::onSearchQueryChange,
                onToggleSearch = viewModel::onToggleSearch
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add application")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // ── Status filter chips (colored pills) ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatusFilterChip(
                    label = "All",
                    selected = state.selectedFilter == null,
                    selectedColor = MaterialTheme.colorScheme.primary,
                    onClick = { viewModel.onFilterChange(null) }
                )
                ApplicationStatus.entries.forEach { status ->
                    StatusFilterChip(
                        label = status.displayName,
                        selected = state.selectedFilter == status,
                        selectedColor = statusColorFor(status),
                        onClick = { viewModel.onFilterChange(status) }
                    )
                }
            }

            // ── Content ──
            when {
                state.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                state.applications.isEmpty() -> {
                    EmptyStateView(
                        icon = Icons.Default.WorkOff,
                        title = "No applications yet",
                        subtitle = "Tap + to add your first job application"
                    )
                }

                else -> {
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(tween(400)) + slideInVertically(
                            initialOffsetY = { it / 6 },
                            animationSpec = tween(400)
                        ),
                        exit = fadeOut()
                    ) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item { Spacer(modifier = Modifier.height(4.dp)) }
                            items(state.applications, key = { it.id }) { app ->
                                JobApplicationCard(
                                    application = app,
                                    onClick = { onApplicationClick(app.id) }
                                )
                            }
                            item { Spacer(modifier = Modifier.height(80.dp)) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusFilterChip(
    label: String,
    selected: Boolean,
    selectedColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .bounceClick(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = if (selected) selectedColor else MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = if (selected) 0.dp else 0.dp
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) androidx.compose.ui.graphics.Color.White
                    else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

private fun statusColorFor(status: ApplicationStatus): androidx.compose.ui.graphics.Color = when (status) {
    ApplicationStatus.BOOKMARKED   -> com.jobtracker.pro.presentation.theme.StatusBookmarked
    ApplicationStatus.APPLIED      -> com.jobtracker.pro.presentation.theme.StatusApplied
    ApplicationStatus.PHONE_SCREEN -> com.jobtracker.pro.presentation.theme.StatusPhoneScreen
    ApplicationStatus.INTERVIEW    -> com.jobtracker.pro.presentation.theme.StatusInterview
    ApplicationStatus.OFFER        -> com.jobtracker.pro.presentation.theme.StatusOffer
    ApplicationStatus.ACCEPTED     -> com.jobtracker.pro.presentation.theme.StatusAccepted
    ApplicationStatus.REJECTED     -> com.jobtracker.pro.presentation.theme.StatusRejected
    ApplicationStatus.WITHDRAWN    -> com.jobtracker.pro.presentation.theme.StatusWithdrawn
}
