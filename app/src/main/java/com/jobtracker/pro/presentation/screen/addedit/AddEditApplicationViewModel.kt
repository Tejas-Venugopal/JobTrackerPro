package com.jobtracker.pro.presentation.screen.addedit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jobtracker.pro.domain.model.ApplicationStatus
import com.jobtracker.pro.domain.model.JobApplication
import com.jobtracker.pro.domain.usecase.job.AddJobApplicationUseCase
import com.jobtracker.pro.domain.usecase.job.GetJobApplicationByIdUseCase
import com.jobtracker.pro.domain.usecase.job.UpdateJobApplicationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for creating or editing a job application.
 */
@HiltViewModel
class AddEditApplicationViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getJobApplicationById: GetJobApplicationByIdUseCase,
    private val addJobApplication: AddJobApplicationUseCase,
    private val updateJobApplication: UpdateJobApplicationUseCase
) : ViewModel() {

    private val applicationId: Long? = savedStateHandle.get<String>("applicationId")?.toLongOrNull()

    private val _state = MutableStateFlow(AddEditApplicationState())
    val state: StateFlow<AddEditApplicationState> = _state.asStateFlow()

    private var existingApplication: JobApplication? = null

    init {
        applicationId?.let { id ->
            viewModelScope.launch {
                val app = getJobApplicationById(id).first()
                if (app != null) {
                    existingApplication = app
                    _state.value = _state.value.copy(
                        companyName = app.companyName,
                        roleTitle = app.roleTitle,
                        status = app.status,
                        location = app.location,
                        salaryRange = app.salaryRange,
                        jobUrl = app.jobUrl,
                        notes = app.notes,
                        isEditing = true
                    )
                }
            }
        }
    }

    fun onCompanyNameChange(value: String) {
        _state.value = _state.value.copy(companyName = value, errorMessage = null)
    }

    fun onRoleTitleChange(value: String) {
        _state.value = _state.value.copy(roleTitle = value, errorMessage = null)
    }

    fun onStatusChange(value: ApplicationStatus) {
        _state.value = _state.value.copy(status = value)
    }

    fun onLocationChange(value: String) {
        _state.value = _state.value.copy(location = value)
    }

    fun onSalaryRangeChange(value: String) {
        _state.value = _state.value.copy(salaryRange = value)
    }

    fun onJobUrlChange(value: String) {
        _state.value = _state.value.copy(jobUrl = value)
    }

    fun onNotesChange(value: String) {
        _state.value = _state.value.copy(notes = value)
    }

    fun onSave() {
        val current = _state.value
        if (current.companyName.isBlank()) {
            _state.value = current.copy(errorMessage = "Company name is required")
            return
        }
        if (current.roleTitle.isBlank()) {
            _state.value = current.copy(errorMessage = "Role title is required")
            return
        }

        _state.value = current.copy(isSaving = true)

        viewModelScope.launch {
            try {
                if (existingApplication != null) {
                    updateJobApplication(
                        existingApplication!!.copy(
                            companyName = current.companyName,
                            roleTitle = current.roleTitle,
                            status = current.status,
                            location = current.location,
                            salaryRange = current.salaryRange,
                            jobUrl = current.jobUrl,
                            notes = current.notes,
                            appliedDateMillis = if (current.status != ApplicationStatus.BOOKMARKED)
                                existingApplication!!.appliedDateMillis ?: System.currentTimeMillis()
                            else null
                        )
                    )
                } else {
                    addJobApplication(
                        JobApplication(
                            companyName = current.companyName,
                            roleTitle = current.roleTitle,
                            status = current.status,
                            location = current.location,
                            salaryRange = current.salaryRange,
                            jobUrl = current.jobUrl,
                            notes = current.notes,
                            appliedDateMillis = if (current.status != ApplicationStatus.BOOKMARKED)
                                System.currentTimeMillis() else null
                        )
                    )
                }
                _state.value = _state.value.copy(isSaving = false, isSaved = true)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isSaving = false,
                    errorMessage = e.message ?: "Failed to save"
                )
            }
        }
    }
}
