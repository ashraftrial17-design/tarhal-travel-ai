package com.tirhal.ai.ui.screens

import android.graphics.Color as AndroidColor
import android.provider.Settings as AndroidSettings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tirhal.ai.data.settings.data.DataStoreLocalSettingsStore
import com.tirhal.ai.data.settings.data.DefaultSettingsRepository
import com.tirhal.ai.data.settings.domain.SettingValue
import com.tirhal.ai.data.settings.domain.SettingsPolicy
import com.tirhal.ai.data.settings.domain.SettingsRepository
import com.tirhal.ai.data.settings.domain.SettingsResolver
import java.math.BigDecimal
import com.tirhal.ai.ui.theme.AppearanceButtonScaleDefinition
import com.tirhal.ai.ui.theme.AppearanceFontScaleDefinition
import com.tirhal.ai.ui.theme.AppearancePrimaryColorDefinition
import com.tirhal.ai.ui.theme.AppearanceThemeModeDefinition
import com.tirhal.ai.ui.theme.hasAccessibleBrandContrast
import kotlinx.coroutines.launch

private val ThemePolicy = SettingsPolicy()
private val PrimaryColorPolicy = SettingsPolicy()
private val FontScalePolicy = SettingsPolicy()
private val ButtonScalePolicy = SettingsPolicy()

private fun parseAccessibleBrandColor(value: String): Color? {
    val normalized = value.trim()
    if (!Regex("#[0-9A-Fa-f]{6}").matches(normalized)) return null
    val color = runCatching { Color(AndroidColor.parseColor(normalized)) }.getOrNull() ?: return null
    return color.takeIf(::hasAccessibleBrandContrast)
}

private val TarhalColorChoices = listOf(
    "#6A3FA0",
    "#00897B",
    "#1565C0",
    "#AD1457",
    "#455A64",
    "#8D6E00"
)

@Composable
fun SettingsCenterSection() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val deviceId = remember {
        AndroidSettings.Secure.getString(context.contentResolver, AndroidSettings.Secure.ANDROID_ID)
            ?.takeIf { it.matches(Regex("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")) }
            ?: "local-device"
    }
    val repository: SettingsRepository = remember(context) {
        DefaultSettingsRepository(DataStoreLocalSettingsStore(context))
    }

    val themeResolution by remember(repository, deviceId) {
        repository.observeResolved(AppearanceThemeModeDefinition, ThemePolicy, userId = "", deviceId = deviceId)
    }.collectAsState(initial = SettingsResolver.resolve(AppearanceThemeModeDefinition))
    val colorResolution by remember(repository, deviceId) {
        repository.observeResolved(AppearancePrimaryColorDefinition, PrimaryColorPolicy, userId = "", deviceId = deviceId)
    }.collectAsState(initial = SettingsResolver.resolve(AppearancePrimaryColorDefinition))
    val fontResolution by remember(repository, deviceId) {
        repository.observeResolved(AppearanceFontScaleDefinition, FontScalePolicy, userId = "", deviceId = deviceId)
    }.collectAsState(initial = SettingsResolver.resolve(AppearanceFontScaleDefinition))
    val buttonResolution by remember(repository, deviceId) {
        repository.observeResolved(AppearanceButtonScaleDefinition, ButtonScalePolicy, userId = "", deviceId = deviceId)
    }.collectAsState(initial = SettingsResolver.resolve(AppearanceButtonScaleDefinition))

    val themeMode = (themeResolution.value as SettingValue.EnumValue).value
    val primaryColorHex = (colorResolution.value as SettingValue.ColorValue).value
    var customColorHex by remember { mutableStateOf(primaryColorHex) }
    LaunchedEffect(primaryColorHex) { customColorHex = primaryColorHex }
    var fontScale by remember { mutableFloatStateOf((fontResolution.value as SettingValue.DecimalValue).value.toFloat()) }
    var buttonScale by remember { mutableFloatStateOf((buttonResolution.value as SettingValue.DecimalValue).value.toFloat()) }

    LaunchedEffect(fontResolution) {
        fontScale = (fontResolution.value as SettingValue.DecimalValue).value.toFloat()
    }
    LaunchedEffect(buttonResolution) {
        buttonScale = (buttonResolution.value as SettingValue.DecimalValue).value.toFloat()
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("مركز إعدادات المظهر وإمكانية الوصول", style = MaterialTheme.typography.titleMedium)
            Text(
                "تُحفظ هذه التفضيلات محلياً على هذا الجهاز حالياً. مزامنتها مع حسابات المكتب والمنصات الأخرى تتطلب ربط الهوية والسياسات بالخادم في مرحلة مستقلة.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text("الوضع المرئي", style = MaterialTheme.typography.titleSmall)
            listOf("system" to "حسب إعداد الجهاز", "light" to "نهاري", "dark" to "ليلي").forEach { (value, label) ->
                Row(
                    modifier = Modifier.fillMaxWidth().clickable {
                        scope.launch {
                            repository.setDeviceOverride(
                                AppearanceThemeModeDefinition, ThemePolicy, deviceId, SettingValue.EnumValue(value)
                            )
                        }
                    },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = themeMode == value,
                        onClick = {
                            scope.launch {
                                repository.setDeviceOverride(
                                    AppearanceThemeModeDefinition, ThemePolicy, deviceId, SettingValue.EnumValue(value)
                                )
                            }
                        }
                    )
                    Text(label, style = MaterialTheme.typography.bodyMedium)
                }
            }

            Text("اللون الأساسي", style = MaterialTheme.typography.titleSmall)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TarhalColorChoices.forEach { hex ->
                    val selected = primaryColorHex.equals(hex, ignoreCase = true)
                    Surface(
                        modifier = Modifier
                            .size(if (selected) 42.dp else 34.dp)
                            .clickable {
                                scope.launch {
                                    repository.setDeviceOverride(
                                        AppearancePrimaryColorDefinition, PrimaryColorPolicy, deviceId,
                                        SettingValue.ColorValue(hex)
                                    )
                                }
                            },
                        shape = CircleShape,
                        color = Color(AndroidColor.parseColor(hex)),
                        border = if (selected) BorderStroke(3.dp, MaterialTheme.colorScheme.onSurface) else null
                    ) {}
                }
            }

            OutlinedTextField(
                value = customColorHex,
                onValueChange = { customColorHex = it.trim().uppercase() },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("أدخل لوناً مخصصاً بصيغة #RRGGBB") },
                supportingText = { Text("مثال: #6A3FA0 — يُقبل اللون عند ضمان تباين النص بمستوى 4.5:1 على الأقل") }
            )
            Button(
                onClick = {
                    val normalized = customColorHex.trim().uppercase()
                    if (parseAccessibleBrandColor(normalized) != null) {
                        scope.launch {
                            repository.setDeviceOverride(
                                AppearancePrimaryColorDefinition, PrimaryColorPolicy, deviceId,
                                SettingValue.ColorValue(normalized)
                            )
                        }
                    }
                },
                enabled = parseAccessibleBrandColor(customColorHex) != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("تطبيق اللون المخصص")
            }

            Text("حجم الخط: ${"%.0f".format(fontScale * 100)}%", style = MaterialTheme.typography.titleSmall)
            Slider(
                value = fontScale,
                onValueChange = { fontScale = it },
                onValueChangeFinished = {
                    scope.launch {
                        repository.setDeviceOverride(
                            AppearanceFontScaleDefinition, FontScalePolicy, deviceId,
                            SettingValue.DecimalValue(BigDecimal.valueOf(fontScale.toDouble()))
                        )
                    }
                },
                valueRange = 0.85f..1.30f
            )

            Text("حجم الأزرار: ${"%.0f".format(buttonScale * 100)}%", style = MaterialTheme.typography.titleSmall)
            Slider(
                value = buttonScale,
                onValueChange = { buttonScale = it },
                onValueChangeFinished = {
                    scope.launch {
                        repository.setDeviceOverride(
                            AppearanceButtonScaleDefinition, ButtonScalePolicy, deviceId,
                            SettingValue.DecimalValue(BigDecimal.valueOf(buttonScale.toDouble()))
                        )
                    }
                },
                valueRange = 0.85f..1.25f
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(AndroidColor.parseColor(primaryColorHex)).copy(alpha = 0.10f),
                shape = MaterialTheme.shapes.medium
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "معاينة التفضيلات",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = (MaterialTheme.typography.titleSmall.fontSize.value * fontScale).sp
                    )
                    Text(
                        "هذا مثال لمعاينة لون الهوية وحجم النص.",
                        fontSize = (MaterialTheme.typography.bodyMedium.fontSize.value * fontScale).sp
                    )
                    Button(
                        onClick = {},
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((48f * buttonScale).dp)
                    ) {
                        Text("زر تجريبي")
                    }
                }
            }

            Spacer(Modifier.height(2.dp))
            Text(
                "الوضع المرئي واللون الأساسي وحجم الخط تُطبّق الآن على واجهة التطبيق كلها. حجم الأزرار ما زال ضمن المعاينة فقط، وسيحتاج إلى توحيد مكوّنات الأزرار قبل تعميمه بأمان.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
