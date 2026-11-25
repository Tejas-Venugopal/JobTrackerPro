package com.jobtracker.pro.presentation.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jobtracker.pro.domain.model.ApplicationStatus
import com.jobtracker.pro.domain.model.JobApplication
import com.jobtracker.pro.presentation.theme.CompanyBadgeShape
import com.jobtracker.pro.presentation.theme.SmallCompanyBadgeShape
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

/**
 * JobHub-signature asymmetric squircle company logo badge with gradient & initial.
 */
@Composable
fun CompanyLogoBadge(
    companyName: String,
    size: Dp = 46.dp,
    modifier: Modifier = Modifier
) {
    val palette = companyGradient(companyName)
    val shape = if (size >= 40.dp) CompanyBadgeShape else SmallCompanyBadgeShape
    val initial = companyName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"

    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 6.dp,
                shape = shape,
                ambientColor = palette.first.copy(alpha = 0.35f),
                spotColor = palette.second.copy(alpha = 0.45f)
            )
            .clip(shape)
            .background(Brush.linearGradient(listOf(palette.first, palette.second))),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            style = if (size >= 40.dp) {
                MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold)
            } else {
                MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold)
            },
            color = Color.White
        )
    }
}

private fun companyGradient(name: String): Pair<Color, Color> {
    val gradients = listOf(
        Color(0xFF958AEE) to Color(0xFF564AB9), // Indigo-Violet
        Color(0xFFFF90B3) to Color(0xFFCC6685), // Rose
        Color(0xFF73CAA9) to Color(0xFF31916D), // Spring Green
        Color(0xFFFFBA88) to Color(0xFFCC7F48), // Warm Orange
        Color(0xFF8FA2FF) to Color(0xFF3269D6), // Mariner Blue
        Color(0xFFF6D87E) to Color(0xFFC2A13D)  // Gold
    )
    return gradients[abs(name.hashCode()) % gradients.size]
}

/**
 * JobHub-style application card with company squircle, status pill,
 * 4-segment stage progress bar, metadata, and soft action/info banner.
 */
@Composable
fun JobApplicationCard(
    application: JobApplication,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accentColor = statusColor(application.status)
    val stageIndex = stageProgressIndex(application.status)
    val dateFormatter = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(22.dp),
                ambientColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
                spotColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)
            )
            .clip(RoundedCornerShape(22.dp))
            .bounceClick(onClick = onClick)
            .animateContentSize(),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // ── Top row: Logo + Role/Company + Status pill ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CompanyLogoBadge(companyName = application.companyName, size = 46.dp)

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = application.roleTitle,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = application.companyName,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }

                StatusChip(status = application.status)
            }

            // ── 4-Segment Stage Progress Bar (JobHub signature) ──
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val stages = listOf("Applied", "In review", "Interview", "Offer")
                    stages.forEachIndexed { idx, _ ->
                        val filled = idx <= stageIndex
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(5.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(
                                    if (filled) accentColor
                                    else MaterialTheme.colorScheme.outlineVariant
                                )
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val stages = listOf("Applied", "In review", "Interview", "Offer")
                    stages.forEachIndexed { idx, label ->
                        val isCurrent = idx == stageIndex
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            color = if (isCurrent) MaterialTheme.colorScheme.onSurface
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // ── Applied date & Salary metadata ──
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                application.appliedDateMillis?.let { millis ->
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)) {
                                append("Applied ")
                            }
                            withStyle(
                                SpanStyle(
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold
                                )
                            ) {
                                append(dateFormatter.format(Date(millis)))
                            }
                        },
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp)
                    )
                }
                if (application.salaryRange.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Payments,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = application.salaryRange,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // ── Soft tinted bottom banner (Location or Notes) ──
            val bannerText = when {
                application.location.isNotBlank() -> application.location
                application.notes.isNotBlank() -> application.notes
                else -> null
            }
            if (bannerText != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = if (application.location.isNotBlank()) "Location" else "Note",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = bannerText,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

private fun stageProgressIndex(status: ApplicationStatus): Int = when (status) {
    ApplicationStatus.BOOKMARKED -> -1
    ApplicationStatus.APPLIED -> 0
    ApplicationStatus.PHONE_SCREEN -> 1
    ApplicationStatus.INTERVIEW -> 2
    ApplicationStatus.OFFER, ApplicationStatus.ACCEPTED -> 3
    ApplicationStatus.REJECTED, ApplicationStatus.WITHDRAWN -> 1
}
