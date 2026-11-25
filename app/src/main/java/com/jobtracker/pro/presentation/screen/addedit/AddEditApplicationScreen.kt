package com.jobtracker.pro.presentation.screen.addedit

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jobtracker.pro.domain.model.ApplicationStatus
import com.jobtracker.pro.presentation.components.bounceClick
import com.jobtracker.pro.presentation.theme.GradientEnd
import com.jobtracker.pro.presentation.theme.GradientMid
import com.jobtracker.pro.presentation.theme.GradientStart

@OptIn(ExperimentalMaterial3Api::class)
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

@OptIn(ExperimentalMaterial3Api::class)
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
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (state.isEditing) "Edit Application" else "New Application",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Error banner
            state.errorMessage?.let { error ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // ── Section: Basic Info ──
            FormSectionLabel("Basic Info")
            StyledTextField(
                value = state.companyName,
                onValueChange = onCompanyNameChange,
                label = "Company Name *"
            )
            StyledTextField(
                value = state.roleTitle,
                onValueChange = onRoleTitleChange,
                label = "Role Title *"
            )

            // ── Section: Status ──
            FormSectionLabel("Status")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ApplicationStatus.entries.forEach { status ->
                    val isSelected = state.status == status
                    val chipColor = statusChipColor(status)
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .bounceClick(onClick = { onStatusChange(status) }),
                        shape = RoundedCornerShape(50),
                        color = if (isSelected) chipColor else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = status.displayName,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // ── Section: Details ──
            FormSectionLabel("Details")
            StyledTextField(
                value = state.location,
                onValueChange = onLocationChange,
                label = "Location"
            )
            StyledTextField(
                value = state.salaryRange,
                onValueChange = onSalaryRangeChange,
                label = "Salary Range"
            )
            StyledTextField(
                value = state.jobUrl,
                onValueChange = onJobUrlChange,
                label = "Job URL"
            )
            StyledTextField(
                value = state.notes,
                onValueChange = onNotesChange,
                label = "Notes",
                singleLine = false,
                minLines = 3,
                maxLines = 6
            )

            Spacer(modifier = Modifier.height(8.dp))

            // ── Gradient save button ──
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .shadow(
                        elevation = 8.dp,
                        shape = RoundedCornerShape(16.dp),
                        ambientColor = GradientStart.copy(alpha = 0.3f),
                        spotColor = GradientEnd.copy(alpha = 0.4f)
                    )
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (!state.isSaving) Brush.linearGradient(listOf(GradientStart, GradientMid, GradientEnd))
                        else Brush.linearGradient(listOf(Color.Gray, Color.Gray))
                    )
                    .bounceClick(onClick = { if (!state.isSaving) onSave() }),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when {
                        state.isSaving -> "Saving…"
                        state.isEditing -> "Update Application"
                        else -> "Add Application"
                    },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun FormSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.primary
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StyledTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = 1
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = singleLine,
        minLines = minLines,
        maxLines = maxLines,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            focusedLabelColor = MaterialTheme.colorScheme.primary
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

private fun statusChipColor(status: ApplicationStatus): Color = when (status) {
    ApplicationStatus.BOOKMARKED   -> com.jobtracker.pro.presentation.theme.StatusBookmarked
    ApplicationStatus.APPLIED      -> com.jobtracker.pro.presentation.theme.StatusApplied
    ApplicationStatus.PHONE_SCREEN -> com.jobtracker.pro.presentation.theme.StatusPhoneScreen
    ApplicationStatus.INTERVIEW    -> com.jobtracker.pro.presentation.theme.StatusInterview
    ApplicationStatus.OFFER        -> com.jobtracker.pro.presentation.theme.StatusOffer
    ApplicationStatus.ACCEPTED     -> com.jobtracker.pro.presentation.theme.StatusAccepted
    ApplicationStatus.REJECTED     -> com.jobtracker.pro.presentation.theme.StatusRejected
    ApplicationStatus.WITHDRAWN    -> com.jobtracker.pro.presentation.theme.StatusWithdrawn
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
