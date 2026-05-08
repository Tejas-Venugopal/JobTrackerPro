package com.jobtracker.pro.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.jobtracker.pro.domain.model.ApplicationStatus
import com.jobtracker.pro.presentation.theme.*

/**
 * A coloured chip displaying the current [ApplicationStatus].
 */
@Composable
fun StatusChip(
    status: ApplicationStatus,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor) = statusColors(status)

    Text(
        text = status.displayName,
        style = MaterialTheme.typography.labelSmall,
        color = textColor,
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor.copy(alpha = 0.15f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

private fun statusColors(status: ApplicationStatus): Pair<Color, Color> = when (status) {
    ApplicationStatus.BOOKMARKED -> StatusBookmarked to StatusBookmarked
    ApplicationStatus.APPLIED -> StatusApplied to StatusApplied
    ApplicationStatus.PHONE_SCREEN -> StatusPhoneScreen to StatusPhoneScreen
    ApplicationStatus.INTERVIEW -> StatusInterview to StatusInterview
    ApplicationStatus.OFFER -> StatusOffer to StatusOffer
    ApplicationStatus.ACCEPTED -> StatusAccepted to StatusAccepted
    ApplicationStatus.REJECTED -> StatusRejected to StatusRejected
    ApplicationStatus.WITHDRAWN -> StatusWithdrawn to StatusWithdrawn
}
