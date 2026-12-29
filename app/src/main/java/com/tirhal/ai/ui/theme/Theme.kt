package com.tirhal.ai.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.provider.Settings as AndroidSettings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Density
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.core.view.WindowCompat
import com.tirhal.ai.data.settings.data.DataStoreLocalSettingsStore
import com.tirhal.ai.ui.components.LocalButtonScale
import com.tirhal.ai.data.settings.data.DefaultSettingsRepository
import com.tirhal.ai.data.settings.domain.SettingValue
import com.tirhal.ai.data.settings.domain.SettingsPolicy
import com.tirhal.ai.data.settings.domain.SettingsRepository

private fun Context.findActivity(): Activity? {
    var current: Context? = this
    while (current != null) {
        if (current is Activity) return current
        current = (current as? ContextWrapper)?.baseContext
    }
    return null
}

private val LightColorScheme = lightColorScheme(
    primary = PrimaryViolet,
    onPrimary = OnPrimaryWhite,
    primaryContainer = PrimaryContainerViolet,
    onPrimaryContainer = OnPrimaryContainerViolet,
    secondary = SecondaryTeal,
    onSecondary = OnSecondaryWhite,
    secondaryContainer = SecondaryContainerTeal,
    onSecondaryContainer = OnSecondaryContainerTeal,
    tertiary = TertiaryAmber,
    onTertiary = OnTertiaryBlack,
    background = BackgroundLight,
    onBackground = OnBackgroundDark,
    surface = SurfaceLight,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = OnSurfaceVariant,
    outline = OutlineBorder,
    error = ErrorRed
)

private val TarhalShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TirhalAITheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val deviceId = remember {
        AndroidSettings.Secure.getString(context.contentResolver, AndroidSettings.Secure.ANDROID_ID)
            ?.takeIf { it.matches(Regex("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")) }
            ?: "local-device"
    }
    val repository: SettingsRepository = remember(context) {
        DefaultSettingsRepository(DataStoreLocalSettingsStore(context))
    }
    val themeMode by remember(repository, deviceId) {
        repository.observeResolved(
            AppearanceThemeModeDefinition, SettingsPolicy(), userId = "", deviceId = deviceId
        )
    }.collectAsState(initial = com.tirhal.ai.data.settings.domain.SettingsResolver.resolve(AppearanceThemeModeDefinition))
    val primaryColor by remember(repository, deviceId) {
        repository.observeResolved(
            AppearancePrimaryColorDefinition, SettingsPolicy(), userId = "", deviceId = deviceId
        )
    }.collectAsState(initial = com.tirhal.ai.data.settings.domain.SettingsResolver.resolve(AppearancePrimaryColorDefinition))
    val fontScale by remember(repository, deviceId) {
        repository.observeResolved(
            AppearanceFontScaleDefinition, SettingsPolicy(), userId = "", deviceId = deviceId
        )
    }.collectAsState(initial = com.tirhal.ai.data.settings.domain.SettingsResolver.resolve(AppearanceFontScaleDefinition))

    val buttonScaleSetting by remember(repository, deviceId) {
        repository.observeResolved(
            AppearanceButtonScaleDefinition, SettingsPolicy(), userId = "", deviceId = deviceId
        )
    }.collectAsState(initial = com.tirhal.ai.data.settings.domain.SettingsResolver.resolve(AppearanceButtonScaleDefinition))
    val buttonScale = (buttonScaleSetting.value as SettingValue.DecimalValue).value.toFloat()

    val selectedMode = (themeMode.value as SettingValue.EnumValue).value
    val useDarkTheme = when (selectedMode) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }
    val primaryHex = (primaryColor.value as SettingValue.ColorValue).value
    val brandPrimary = runCatching { Color(android.graphics.Color.parseColor(primaryHex)) }
        .getOrDefault(PrimaryViolet)
    val onBrandPrimary = contrastingContentColor(brandPrimary)
    val primaryContainer = brandPrimaryContainer(brandPrimary, darkTheme = useDarkTheme)
    val onPrimaryContainer = contrastingContentColor(primaryContainer)
    val colorScheme = if (useDarkTheme) {
        darkColorScheme(
            primary = brandPrimary,
            onPrimary = onBrandPrimary,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer
        )
    } else {
        lightColorScheme(
            primary = brandPrimary,
            onPrimary = onBrandPrimary,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            secondary = SecondaryTeal,
            onSecondary = OnSecondaryWhite,
            tertiary = TertiaryAmber,
            onTertiary = OnTertiaryBlack,
            background = BackgroundLight,
            onBackground = OnBackgroundDark,
            surface = SurfaceLight,
            onSurface = OnSurfaceDark,
            surfaceVariant = SurfaceVariant,
            onSurfaceVariant = OnSurfaceVariant,
            outline = OutlineBorder,
            error = ErrorRed
        )
    }
    val scale = (fontScale.value as SettingValue.DecimalValue).value.toFloat()
    val density = LocalDensity.current
    val scaledDensity = remember(density, scale) { Density(density = density.density, fontScale = density.fontScale * scale) }
    val view = androidx.compose.ui.platform.LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            view.context.findActivity()?.window?.let { window ->
                window.statusBarColor = colorScheme.primary.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = shouldUseDarkStatusBarIcons(colorScheme.primary)
            }
        }
    }

    CompositionLocalProvider(
        LocalDensity provides scaledDensity,
        LocalButtonScale provides buttonScale
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = TarhalShapes,
            content = content
        )
    }
}
