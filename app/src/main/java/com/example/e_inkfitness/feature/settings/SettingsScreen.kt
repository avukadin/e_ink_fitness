package com.example.e_inkfitness.feature.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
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
import com.mudita.mmd.components.text.TextMMD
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

private val SettingsRowPadding = 20.dp
private val SettingsDividerThickness = 1.dp
private val SettingsRowDividerInset = 92.dp

@Composable
private fun SettingsRowDivider(startInset: Dp = SettingsRowDividerInset) {
    HorizontalDividerMMD(
        modifier = Modifier.padding(start = startInset),
        thickness = SettingsDividerThickness,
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
                title = { TextMMD(title, fontWeight = FontWeight.Bold) },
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
    title: String,
    subtitle: String,
    icon: ImageVector? = null,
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
            .padding(horizontal = SettingsRowPadding, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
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
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = if (icon != null) 16.dp else 0.dp),
        ) {
            TextMMD(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            TextMMD(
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
                label = { TextMMD("Weight ($unitLabel)", style = MaterialTheme.typography.titleMedium) },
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
        TextMMD(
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
            TextMMD(
                text = "No rides yet",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(20.dp),
            )
        } else {
            RideHistoryList(
                rideHistory = rideHistory,
                units = units,
                onDeleteRequested = { rideToDelete = it },
            )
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

@Composable
private fun RideHistoryList(
    rideHistory: List<RideHistoryEntry>,
    units: Units,
    onDeleteRequested: (RideHistoryEntry) -> Unit,
) {
    val listState = rememberLazyListState()
    val scrollStep by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            fullRowsPerPage(
                viewportHeight = layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset,
                rowHeights = layoutInfo.visibleItemsInfo.map { it.size },
            )
        }
    }

    // Blank space after the last row lets the last page start at the top of a row. Otherwise its
    // first row would be cut off, and swiping back up would skip it.
    val lastPagePadding by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val tallestRow = layoutInfo.visibleItemsInfo.maxOfOrNull { it.size } ?: 0
            val viewportHeight = layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset
            (viewportHeight - scrollStep * tallestRow).coerceAtLeast(0)
        }
    }
    // The last row has no divider, so it is slightly shorter than the others
    val bottomPadding = with(LocalDensity.current) { lastPagePadding.toDp() } + SettingsDividerThickness

    // LazyColumnMMD jumps scrollStep rows per swipe. Its swipe handler keeps the first
    // scrollStep it was given, so the list has to be recreated when the step changes.
    key(scrollStep) {
        LazyColumnMMD(
            modifier = Modifier.fillMaxWidth(),
            state = listState,
            contentPadding = PaddingValues(bottom = bottomPadding),
            scrollStep = scrollStep,
        ) {
            itemsIndexed(rideHistory, key = { _, entry -> entry.dateMillis }) { index, entry ->
                RideHistoryRow(
                    entry = entry,
                    units = units,
                    onDeleteRequested = { onDeleteRequested(entry) },
                )
                if (index != rideHistory.lastIndex) {
                    SettingsRowDivider(startInset = SettingsRowPadding)
                }
            }
        }
    }
}

/**
 * How many whole rows fit on screen. Scrolling by this many never skips a row that was only
 * partly visible.
 */
internal fun fullRowsPerPage(viewportHeight: Int, rowHeights: List<Int>): Int {
    val tallestRow = rowHeights.maxOrNull() ?: 0
    if (tallestRow <= 0) return 1
    return (viewportHeight / tallestRow).coerceAtLeast(1)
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
            TextMMD(text = "Delete this ride?", fontSize = 28.sp)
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
                    TextMMD("Cancel")
                }
                ButtonMMD(
                    onClick = onConfirm,
                    modifier = Modifier.weight(1f),
                ) {
                    TextMMD("Delete")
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
