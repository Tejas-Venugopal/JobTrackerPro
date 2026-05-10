package com.jobtracker.pro.presentation.screen.addedit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jobtracker.pro.domain.model.ApplicationStatus

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditApplicationScreen(
    onBack: () -> Unit,
    viewModel: AddEditApplicationViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) onBack()
    }

    AddEditApplicationContent(
        state = state,
        onBack = onBack,
        onCompanyNameChange = viewModel::onCompanyNameChange,
        onRoleTitleChange = viewModel::onRoleTitleChange,
        onStatusChange = viewModel::onStatusChange,
        onLocationChange = viewModel::onLocationChange,
        onSalaryRangeChange = viewModel::onSalaryRangeChange,
        onJobUrlChange = viewModel::onJobUrlChange,
        onNotesChange = viewModel::onNotesChange,
        onSave = viewModel::onSave
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditApplicationContent(
    state: AddEditApplicationState,
    onBack: () -> Unit,
    onCompanyNameChange: (String) -> Unit,
    onRoleTitleChange: (String) -> Unit,
    onStatusChange: (ApplicationStatus) -> Unit,
    onLocationChange: (String) -> Unit,
    onSalaryRangeChange: (String) -> Unit,
    onJobUrlChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onSave: () -> Unit
) {

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(
                        if (state.isEditing) "Edit Application" else "New Application",
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                scrollBehavior = scrollBehavior
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Error banner
            state.errorMessage?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            OutlinedTextField(
                value = state.companyName,
                onValueChange = onCompanyNameChange,
                label = { Text("Company Name *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.roleTitle,
                onValueChange = onRoleTitleChange,
                label = { Text("Role Title *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Status selection
            Text("Status", style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ApplicationStatus.entries.forEach { status ->
                    FilterChip(
                        selected = state.status == status,
                        onClick = { onStatusChange(status) },
                        label = { Text(status.displayName) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }

            OutlinedTextField(
                value = state.location,
                onValueChange = onLocationChange,
                label = { Text("Location") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.salaryRange,
                onValueChange = onSalaryRangeChange,
                label = { Text("Salary Range") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.jobUrl,
                onValueChange = onJobUrlChange,
                label = { Text("Job URL") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.notes,
                onValueChange = onNotesChange,
                label = { Text("Notes") },
                minLines = 3,
                maxLines = 6,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onSave,
                enabled = !state.isSaving,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (state.isSaving) "Saving…"
                    else if (state.isEditing) "Update Application"
                    else "Add Application"
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AddEditApplicationPreview() {
    com.jobtracker.pro.presentation.theme.JobTrackerTheme {
        AddEditApplicationContent(
            state = AddEditApplicationState(),
            onBack = {},
            onCompanyNameChange = {},
            onRoleTitleChange = {},
            onStatusChange = {},
            onLocationChange = {},
            onSalaryRangeChange = {},
            onJobUrlChange = {},
            onNotesChange = {},
            onSave = {}
        )
    }
}
