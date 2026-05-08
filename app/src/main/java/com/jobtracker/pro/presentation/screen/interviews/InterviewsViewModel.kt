package com.jobtracker.pro.presentation.screen.interviews

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jobtracker.pro.domain.repository.InterviewRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

/**
 * ViewModel for the Interviews screen.
 * Splits all interviews into upcoming vs. past buckets.
 */
@HiltViewModel
class InterviewsViewModel @Inject constructor(
    repository: InterviewRepository
) : ViewModel() {

    private val _state = MutableStateFlow(InterviewsState())
    val state: StateFlow<InterviewsState> = _state.asStateFlow()

    init {
        repository.getAllInterviews()
            .map { all ->
                val now = System.currentTimeMillis()
                val upcoming = all.filter { it.dateTimeMillis > now && !it.isCompleted }
                    .sortedBy { it.dateTimeMillis }
                val past = all.filter { it.dateTimeMillis <= now || it.isCompleted }
                    .sortedByDescending { it.dateTimeMillis }
                InterviewsState(
                    upcomingInterviews = upcoming,
                    pastInterviews = past,
                    isLoading = false
                )
            }
            .onEach { _state.value = it }
            .launchIn(viewModelScope)
    }
}
