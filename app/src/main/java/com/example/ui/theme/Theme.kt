package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.model.UserRole

private val StudentLightScheme = lightColorScheme(
    primary = StudentPrimary,
    onPrimary = StudentOnPrimary,
    primaryContainer = StudentPrimaryContainer,
    onPrimaryContainer = StudentOnPrimaryContainer,
    secondary = StudentSecondary,
    onSecondary = StudentOnSecondary,
    secondaryContainer = StudentSecondaryContainer,
    onSecondaryContainer = StudentOnSecondaryContainer,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline
)

private val StudentDarkScheme = darkColorScheme(
    primary = StudentPrimaryDark,
    onPrimary = StudentOnPrimaryDark,
    primaryContainer = StudentPrimaryContainerDark,
    onPrimaryContainer = StudentOnPrimaryContainerDark,
    secondary = StudentSecondary,
    onSecondary = StudentOnSecondary,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline
)

private val InstructorLightScheme = lightColorScheme(
    primary = InstructorPrimary,
    onPrimary = InstructorOnPrimary,
    primaryContainer = InstructorPrimaryContainer,
    onPrimaryContainer = InstructorOnPrimaryContainer,
    secondary = InstructorSecondary,
    onSecondary = InstructorOnSecondary,
    secondaryContainer = InstructorSecondaryContainer,
    onSecondaryContainer = InstructorOnSecondaryContainer,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline
)

private val InstructorDarkScheme = darkColorScheme(
    primary = InstructorPrimaryDark,
    onPrimary = InstructorOnPrimaryDark,
    primaryContainer = InstructorPrimaryContainerDark,
    onPrimaryContainer = InstructorOnPrimaryContainerDark,
    secondary = InstructorSecondary,
    onSecondary = InstructorOnSecondary,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline
)

private val UniSyncShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun UniSyncTheme(
    role: UserRole = UserRole.STUDENT,
    darkTheme: Boolean = false,
    isRtlScript: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when (role) {
        UserRole.STUDENT -> if (darkTheme) StudentDarkScheme else StudentLightScheme
        UserRole.INSTRUCTOR -> if (darkTheme) InstructorDarkScheme else InstructorLightScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = buildUniSyncTypography(isRtlScript),
        shapes = UniSyncShapes,
        content = content
    )
}
