package com.jobtracker.pro.presentation.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val JobTrackerShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

// Extra shape tokens not in M3 Shapes
val PillShape = RoundedCornerShape(50)
val CardShape = RoundedCornerShape(20.dp)
val ChipShape = RoundedCornerShape(50)
