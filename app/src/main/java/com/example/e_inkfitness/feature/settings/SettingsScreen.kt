package com.example.e_inkfitness.feature.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.DirectionsBike
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.e_inkfitness.core.model.RideHistoryEntry
import com.example.e_inkfitness.core.model.Units
import com.example.e_inkfitness.core.tools.UnitConversion
import com.mudita.mmd.components.bottom_sheet.ModalBottomSheetMMD
import com.mudita.mmd.components.bottom_sheet.rememberModalBottomSheetMMDState
import com.mudita.mmd.components.buttons.ButtonMMD
import com.mudita.mmd.components.buttons.OutlinedButtonMMD
import com.mudita.mmd.components.divider.HorizontalDividerMMD
import com.mudita.mmd.components.lazy.LazyColumnMMD
import com.mudita.mmd.components.radio_button.RadioButtonMMD
import com.mudita.mmd.components.text_field.TextFieldMMD
import com.mudita.mmd.components.top_app_bar.TopAppBarMMD
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class SettingsPage {
    MAIN, WEIGHT, UNITS, HISTORY
}

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onBack: () -> Unit,
    onUnitsChanged: (Units) -> Unit,
    onWeightChanged: (Float) -> Unit,
    onDeleteRide: (RideHistoryEntry) -> Unit,
) {
    var page by remember { mutableStateOf(SettingsPage.MAIN) }

    BackHandler(enabled = page != SettingsPage.MAIN) {
        page = SettingsPage.MAIN
    }

    when (page) {
        SettingsPage.MAIN -> SettingsMainScreen(
            uiState = uiState,
            onBack = onBack,
            onWeightClick = { page = SettingsPage.WEIGHT },
            onUnitsClick = { page = SettingsPage.UNITS },
            onHistoryClick = { page = SettingsPage.HISTORY },
        )

        SettingsPage.WEIGHT -> WeightScreen(
            weightKg = uiState.weightKg,
            units = uiState.units,
            onBack = { page = SettingsPage.MAIN },
            onWeightChanged = onWeightChanged,
        )

        SettingsPage.UNITS -> UnitsScreen(
            units = uiState.units,
            onBack = { page = SettingsPage.MAIN },
            onUnitsChanged = onUnitsChanged,
        )

        SettingsPage.HISTORY -> RideHistoryScreen(
            rideHistory = uiState.rideHistory,
            units = uiState.units,
            onBack = { page = SettingsPage.MAIN },
            onDeleteRide = onDeleteRide,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsMainScreen(
    uiState: SettingsUiState,
    onBack: () -> Unit,
    onWeightClick: () -> Unit,
    onUnitsClick: () -> Unit,
    onHistoryClick: () -> Unit,
) {
    val unitLabel = when (uiState.units) {
        Units.METRIC -> "kg"
        Units.IMPERIAL -> "lbs"
    }
    val weightSubtitle = formatWeight(UnitConversion.convertWeight(uiState.weightKg, uiState.units)) + " $unitLabel"
    val unitsSubtitle = when (uiState.units) {
        Units.METRIC -> "Metric"
        Units.IMPERIAL -> "Imperial"
    }
    val historySubtitle = when (uiState.rideHistory.size) {
        0 -> "No rides yet"
        1 -> "1 ride"
        else -> "${uiState.rideHistory.size} rides"
    }

    SettingsScaffold(title = "Settings", onBack = onBack) {
        Column {
            SettingsListRow(
                icon = Icons.Outlined.MonitorWeight,
                title = "System Weight",
                subtitle = weightSubtitle,
                onClick = onWeightClick,
            )
            SettingsRowDivider()
            SettingsListRow(
                icon = Icons.Outlined.Straighten,
                title = "Units",
                subtitle = unitsSubtitle,
                onClick = onUnitsClick,
            )
            SettingsRowDivider()
            SettingsListRow(
                icon = Icons.Outlined.History,
                title = "Ride History",
                subtitle = historySubtitle,
                onClick = onHistoryClick,
            )
        }
    }
}

private val SettingsRowDividerInset = 92.dp

@Composable
private fun SettingsRowDivider() {
    HorizontalDividerMMD(
        modifier = Modifier.padding(start = SettingsRowDividerInset),
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsScaffold(
    title: String,
    onBack: () -> Unit,
    content: @Composable () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBarMMD(
                title = { Text(title, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            content()
        }
    }
}

@Composable
private fun SettingsListRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit = {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    },
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .border(
                    width = 1.5.dp,
                    color = MaterialTheme.colorScheme.outline,
                    shape = RoundedCornerShape(16.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 16.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        trailing()
    }
}

@Composable
private fun WeightScreen(
    weightKg: Float,
    units: Units,
    onBack: () -> Unit,
    onWeightChanged: (Float) -> Unit,
) {
    val unitLabel = when (units) {
        Units.METRIC -> "kg"
        Units.IMPERIAL -> "lbs"
    }
    var weightText by remember(units) {
        mutableStateOf(formatWeight(UnitConversion.convertWeight(weightKg, units)))
    }

    SettingsScaffold(title = "System Weight", onBack = onBack) {
        Column(modifier = Modifier.padding(20.dp)) {
            TextFieldMMD(
                value = weightText,
                onValueChange = { newText ->
                    val filtered = newText.filter { it.isDigit() }
                    weightText = filtered
                    filtered.toFloatOrNull()?.let { value ->
                        if (value > 0f) {
                            onWeightChanged(UnitConversion.convertWeightToKg(value, units))
                        }
                    }
                },
                label = { Text("Weight ($unitLabel)", style = MaterialTheme.typography.titleMedium) },
                textStyle = MaterialTheme.typography.headlineMedium,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun UnitsScreen(
    units: Units,
    onBack: () -> Unit,
    onUnitsChanged: (Units) -> Unit,
) {
    SettingsScaffold(title = "Units", onBack = onBack) {
        Column {
            UnitsOption(
                label = "Metric (kg, km/h)",
                selected = units == Units.METRIC,
                onClick = { onUnitsChanged(Units.METRIC) },
            )
            HorizontalDividerMMD(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
            )
            UnitsOption(
                label = "Imperial (lbs, mph)",
                selected = units == Units.IMPERIAL,
                onClick = { onUnitsChanged(Units.IMPERIAL) },
            )
        }
    }
}

@Composable
private fun UnitsOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButtonMMD(selected = selected, onClick = onClick)
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(start = 12.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RideHistoryScreen(
    rideHistory: List<RideHistoryEntry>,
    units: Units,
    onBack: () -> Unit,
    onDeleteRide: (RideHistoryEntry) -> Unit,
) {
    var rideToDelete by remember { mutableStateOf<RideHistoryEntry?>(null) }

    SettingsScaffold(title = "Ride History", onBack = onBack) {
        if (rideHistory.isEmpty()) {
            Text(
                text = "No rides yet",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(20.dp),
            )
        } else {
            LazyColumnMMD(modifier = Modifier.fillMaxWidth()) {
                itemsIndexed(rideHistory, key = { _, entry -> entry.dateMillis }) { index, entry ->
                    RideHistoryRow(
                        entry = entry,
                        units = units,
                        onDeleteRequested = { rideToDelete = entry },
                    )
                    if (index != rideHistory.lastIndex) {
                        SettingsRowDivider()
                    }
                }
            }
        }
    }

    rideToDelete?.let { entry ->
        DeleteRideConfirmationSheet(
            onDismiss = { rideToDelete = null },
            onConfirm = {
                onDeleteRide(entry)
                rideToDelete = null
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DeleteRideConfirmationSheet(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    ModalBottomSheetMMD(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetMMDState(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text = "Delete this ride?", fontSize = 28.sp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                OutlinedButtonMMD(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Cancel")
                }
                ButtonMMD(
                    onClick = onConfirm,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Delete")
                }
            }
        }
    }
}

private fun formatWeight(value: Float): String {
    return Math.round(value).toString()
}

@Composable
private fun RideHistoryRow(
    entry: RideHistoryEntry,
    units: Units,
    onDeleteRequested: () -> Unit,
) {
    val avgSpeed = UnitConversion.convertSpeed(entry.avgSpeedMs, units)
    val speedUnit = when (units) {
        Units.METRIC -> "km/h"
        Units.IMPERIAL -> "mph"
    }
    val distance = UnitConversion.convertDistance(entry.distanceMeters, units)
    val distanceUnit = when (units) {
        Units.METRIC -> "km"
        Units.IMPERIAL -> "mi"
    }
    val dateText = remember(entry.dateMillis) {
        SimpleDateFormat("MMM d, yyyy HH:mm", Locale.US).format(Date(entry.dateMillis))
    }
    val distanceLine = String.format(
        Locale.US,
        "%.1f %s · %.1f %s",
        distance,
        distanceUnit,
        avgSpeed,
        speedUnit,
    )
    val durationLine = "${formatRideDuration(entry.durationSeconds)} · ${entry.calories.toInt()} cal"

    SettingsListRow(
        icon = Icons.AutoMirrored.Outlined.DirectionsBike,
        title = dateText,
        subtitle = "$distanceLine\n$durationLine",
        trailing = {
            IconButton(onClick = onDeleteRequested) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = "Delete ride",
                    modifier = Modifier.size(32.dp),
                )
            }
        },
    )
}

private fun formatRideDuration(seconds: Float): String {
    val totalSeconds = seconds.toInt()
    if (totalSeconds < 60) {
        return "$totalSeconds Sec."
    }
    val totalMinutes = Math.round(totalSeconds / 60f)
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return if (hours > 0) {
        "$hours Hr. $minutes Min."
    } else {
        "$minutes Min."
    }
}
