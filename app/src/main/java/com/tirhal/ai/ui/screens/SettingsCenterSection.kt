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
import com.tirhal.ai.data.settings.domain.SettingDataType
import com.tirhal.ai.data.settings.domain.SettingDefinition
import com.tirhal.ai.data.settings.domain.SettingScope
import com.tirhal.ai.data.settings.domain.SettingValue
import com.tirhal.ai.data.settings.domain.SettingsPolicy
import com.tirhal.ai.data.settings.domain.SettingsRepository
import com.tirhal.ai.data.settings.domain.SettingsResolver
import java.math.BigDecimal
import kotlinx.coroutines.launch

private val ThemeModeDefinition = SettingDefinition(
    key = "appearance.theme_mode",
    scope = SettingScope.DEVICE,
    dataType = SettingDataType.ENUM,
    defaultValue = SettingValue.EnumValue("system"),
    allowedValues = setOf(
        SettingValue.EnumValue("light"),
        SettingValue.EnumValue("dark"),
        SettingValue.EnumValue("system")
    )
)

private val PrimaryColorDefinition = SettingDefinition(
    key = "appearance.primary_color",
    scope = SettingScope.DEVICE,
    dataType = SettingDataType.COLOR,
    defaultValue = SettingValue.ColorValue("#6A3FA0")
)

private val FontScaleDefinition = SettingDefinition(
    key = "typography.font_scale",
    scope = SettingScope.DEVICE,
    dataType = SettingDataType.DECIMAL,
    defaultValue = SettingValue.DecimalValue(BigDecimal("1.0")),
    minDecimal = BigDecimal("0.85"),
    maxDecimal = BigDecimal("1.30")
)

private val ButtonScaleDefinition = SettingDefinition(
    key = "interaction.button_scale",
    scope = SettingScope.DEVICE,
    dataType = SettingDataType.DECIMAL,
    defaultValue = SettingValue.DecimalValue(BigDecimal("1.0")),
    minDecimal = BigDecimal("0.85"),
    maxDecimal = BigDecimal("1.25")
)

private val ThemePolicy = SettingsPolicy()
private val PrimaryColorPolicy = SettingsPolicy()
private val FontScalePolicy = SettingsPolicy()
private val ButtonScalePolicy = SettingsPolicy()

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
        repository.observeResolved(ThemeModeDefinition, ThemePolicy, userId = "", deviceId = deviceId)
    }.collectAsState(initial = SettingsResolver.resolve(ThemeModeDefinition))
    val colorResolution by remember(repository, deviceId) {
        repository.observeResolved(PrimaryColorDefinition, PrimaryColorPolicy, userId = "", deviceId = deviceId)
    }.collectAsState(initial = SettingsResolver.resolve(PrimaryColorDefinition))
    val fontResolution by remember(repository, deviceId) {
        repository.observeResolved(FontScaleDefinition, FontScalePolicy, userId = "", deviceId = deviceId)
    }.collectAsState(initial = SettingsResolver.resolve(FontScaleDefinition))
    val buttonResolution by remember(repository, deviceId) {
        repository.observeResolved(ButtonScaleDefinition, ButtonScalePolicy, userId = "", deviceId = deviceId)
    }.collectAsState(initial = SettingsResolver.resolve(ButtonScaleDefinition))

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
                                ThemeModeDefinition, ThemePolicy, deviceId, SettingValue.EnumValue(value)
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
                                    ThemeModeDefinition, ThemePolicy, deviceId, SettingValue.EnumValue(value)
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
                                        PrimaryColorDefinition, PrimaryColorPolicy, deviceId,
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
                supportingText = { Text("مثال: #6A3FA0") }
            )
            Button(
                onClick = {
                    val normalized = customColorHex.trim().uppercase()
                    val valid = Regex("#[0-9A-F]{6}").matches(normalized)
                    if (valid) {
                        scope.launch {
                            repository.setDeviceOverride(
                                PrimaryColorDefinition, PrimaryColorPolicy, deviceId,
                                SettingValue.ColorValue(normalized)
                            )
                        }
                    }
                },
                enabled = Regex("#[0-9A-Fa-f]{6}").matches(customColorHex.trim()),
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
                            FontScaleDefinition, FontScalePolicy, deviceId,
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
                            ButtonScaleDefinition, ButtonScalePolicy, deviceId,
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
                        color = Color(AndroidColor.parseColor(primaryColorHex)),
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
