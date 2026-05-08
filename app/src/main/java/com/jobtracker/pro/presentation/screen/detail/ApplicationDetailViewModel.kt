package com.jobtracker.pro.presentation.screen.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jobtracker.pro.domain.model.JobApplication
import com.jobtracker.pro.domain.usecase.contact.GetContactsForApplicationUseCase
import com.jobtracker.pro.domain.usecase.interview.GetUpcomingInterviewsUseCase
import com.jobtracker.pro.domain.usecase.job.DeleteJobApplicationUseCase
import com.jobtracker.pro.domain.usecase.job.GetJobApplicationByIdUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the application detail screen.
 */
@HiltViewModel
class ApplicationDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    getJobApplicationById: GetJobApplicationByIdUseCase,
    getContactsForApplication: GetContactsForApplicationUseCase,
    private val deleteJobApplication: DeleteJobApplicationUseCase
) : ViewModel() {

    private val applicationId: Long = checkNotNull(savedStateHandle["applicationId"])

    private val _state = MutableStateFlow(ApplicationDetailState())
    val state: StateFlow<ApplicationDetailState> = _state.asStateFlow()

    init {
        combine(
            getJobApplicationById(applicationId).filterNotNull(),
            getContactsForApplication(applicationId)
        ) { application, contacts ->
            ApplicationDetailState(
                application = application,
                contacts = contacts,
                isLoading = false
            )
        }
            .onEach { _state.value = it }
            .launchIn(viewModelScope)
    }

    fun onDelete(onDeleted: () -> Unit) {
        val app = _state.value.application ?: return
        viewModelScope.launch {
            deleteJobApplication(app)
            onDeleted()
        }
    }
}
