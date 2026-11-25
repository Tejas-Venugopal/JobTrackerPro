package com.jobtracker.pro.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.jobtracker.pro.domain.model.ApplicationStatus
import com.jobtracker.pro.presentation.theme.*

/**
 * A coloured pill badge displaying the current [ApplicationStatus] with an icon.
 */
@Composable
fun StatusChip(
    status: ApplicationStatus,
    modifier: Modifier = Modifier
) {
    val (bgColor, icon) = statusMeta(status)

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bgColor.copy(alpha = 0.15f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = bgColor,
            modifier = Modifier.size(12.dp)
        )
        Text(
            text = status.displayName,
            style = MaterialTheme.typography.labelSmall,
            color = bgColor
        )
    }
}

private fun statusMeta(status: ApplicationStatus): Pair<Color, ImageVector> = when (status) {
    ApplicationStatus.BOOKMARKED   -> StatusBookmarked   to Icons.Default.Bookmark
    ApplicationStatus.APPLIED      -> StatusApplied      to Icons.AutoMirrored.Filled.Send
    ApplicationStatus.PHONE_SCREEN -> StatusPhoneScreen  to Icons.Default.Phone
    ApplicationStatus.INTERVIEW    -> StatusInterview    to Icons.Default.Groups
    ApplicationStatus.OFFER        -> StatusOffer        to Icons.Default.Stars
    ApplicationStatus.ACCEPTED     -> StatusAccepted     to Icons.Default.CheckCircle
    ApplicationStatus.REJECTED     -> StatusRejected     to Icons.Default.Cancel
    ApplicationStatus.WITHDRAWN    -> StatusWithdrawn    to Icons.AutoMirrored.Filled.ExitToApp
}
