package com.example.giroracing.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.giroracing.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    sensitivity: Float,
    vibrationEnabled: Boolean,
    autoSyncScores: Boolean,
    wifiOnly: Boolean,
    notificationsEnabled: Boolean,
    onSensitivityChange: (Float) -> Unit,
    onVibrationChange: (Boolean) -> Unit,
    onAutoSyncChange: (Boolean) -> Unit,
    onWifiOnlyChange: (Boolean) -> Unit,
    onNotificationsChange: (Boolean) -> Unit,
    onBackClick: () -> Unit
) {
    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF4CAF50), Color(0xFF1B5E20))
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(id = R.string.settings).uppercase(),
                        fontWeight = FontWeight.Black,
                        fontSize = 24.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1B5E20),
                    titleContentColor = Color.White
                )
            )
        },
        containerColor = Color.Transparent
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundGradient)
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionTitle(stringResource(id = R.string.gameplay_settings))

                SettingsCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(id = R.string.accelerometer_sensitivity),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(id = R.string.sensitivity_value, sensitivity.toInt()),
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 13.sp
                        )
                        Slider(
                            value = sensitivity,
                            onValueChange = onSensitivityChange,
                            valueRange = 5f..35f,
                            steps = 5,
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFFFFD600),
                                activeTrackColor = Color(0xFFFFD600)
                            )
                        )
                    }
                }

                SettingsCard {
                    SettingsToggle(
                        title = stringResource(id = R.string.vibration_on_crash),
                        subtitle = stringResource(id = R.string.vibration_description),
                        checked = vibrationEnabled,
                        onCheckedChange = onVibrationChange
                    )
                }

                SectionTitle(stringResource(id = R.string.network_settings))

                SettingsCard {
                    SettingsToggle(
                        title = stringResource(id = R.string.auto_sync_scores),
                        subtitle = stringResource(id = R.string.auto_sync_description),
                        checked = autoSyncScores,
                        onCheckedChange = onAutoSyncChange
                    )
                }

                SettingsCard {
                    SettingsToggle(
                        title = stringResource(id = R.string.wifi_only_mode),
                        subtitle = stringResource(id = R.string.wifi_only_description),
                        checked = wifiOnly,
                        onCheckedChange = onWifiOnlyChange
                    )
                }

                SectionTitle(stringResource(id = R.string.notification_settings))

                SettingsCard {
                    SettingsToggle(
                        title = stringResource(id = R.string.push_notifications),
                        subtitle = stringResource(id = R.string.notifications_description),
                        checked = notificationsEnabled,
                        onCheckedChange = onNotificationsChange
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text.uppercase(),
        color = Color(0xFFFFD600),
        fontWeight = FontWeight.Black,
        fontSize = 14.sp,
        modifier = Modifier.padding(start = 4.dp, top = 8.dp)
    )
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2E7D32))
    ) {
        content()
    }
}

@Composable
private fun SettingsToggle(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(text = subtitle, color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFFFFD600),
                checkedTrackColor = Color(0xFF388E3C)
            )
        )
    }
}
