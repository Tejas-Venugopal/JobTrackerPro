package com.jobtracker.pro.presentation.screen.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jobtracker.pro.domain.usecase.interview.GetUpcomingInterviewsUseCase
import com.jobtracker.pro.domain.usecase.job.GetApplicationStatsUseCase
import com.jobtracker.pro.domain.usecase.job.GetJobApplicationsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

/**
 * ViewModel for the Dashboard screen.
 * Exposes a single [StateFlow] following UDF.
 */
@HiltViewModel
class DashboardViewModel @Inject constructor(
    getApplicationStats: GetApplicationStatsUseCase,
    getJobApplications: GetJobApplicationsUseCase,
    getUpcomingInterviews: GetUpcomingInterviewsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(DashboardState())
    val state: StateFlow<DashboardState> = _state.asStateFlow()

    init {
        combine(
            getApplicationStats(),
            getJobApplications().map { it.take(5) },
            getUpcomingInterviews().map { it.take(3) }
        ) { stats, recentApps, upcomingInterviews ->
            DashboardState(
                stats = stats,
                recentApplications = recentApps,
                upcomingInterviews = upcomingInterviews,
                isLoading = false
            )
        }
            .onEach { _state.value = it }
            .launchIn(viewModelScope)
    }
}
