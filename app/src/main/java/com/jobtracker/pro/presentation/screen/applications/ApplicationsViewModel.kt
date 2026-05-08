package com.jobtracker.pro.presentation.screen.applications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jobtracker.pro.domain.model.ApplicationStatus
import com.jobtracker.pro.domain.usecase.job.GetJobApplicationsUseCase
import com.jobtracker.pro.domain.usecase.job.SearchJobApplicationsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

/**
 * ViewModel for the Applications list screen.
 * Supports search and status filtering while exposing a single [StateFlow].
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ApplicationsViewModel @Inject constructor(
    private val getJobApplications: GetJobApplicationsUseCase,
    private val searchJobApplications: SearchJobApplicationsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ApplicationsState())
    val state: StateFlow<ApplicationsState> = _state.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    private val _selectedFilter = MutableStateFlow<ApplicationStatus?>(null)

    init {
        _searchQuery
            .flatMapLatest { query ->
                if (query.isBlank()) getJobApplications()
                else searchJobApplications(query)
            }
            .map { apps ->
                val filter = _selectedFilter.value
                if (filter != null) apps.filter { it.status == filter } else apps
            }
            .onEach { filtered ->
                _state.value = _state.value.copy(
                    applications = filtered,
                    isLoading = false
                )
            }
            .launchIn(viewModelScope)
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        _state.value = _state.value.copy(searchQuery = query)
    }

    fun onToggleSearch() {
        val newActive = !_state.value.isSearchActive
        _state.value = _state.value.copy(
            isSearchActive = newActive,
            searchQuery = if (!newActive) "" else _state.value.searchQuery
        )
        if (!newActive) _searchQuery.value = ""
    }

    fun onFilterChange(status: ApplicationStatus?) {
        _selectedFilter.value = status
        _state.value = _state.value.copy(selectedFilter = status)
        // Re-trigger the flow
        _searchQuery.value = _state.value.searchQuery
    }
}
