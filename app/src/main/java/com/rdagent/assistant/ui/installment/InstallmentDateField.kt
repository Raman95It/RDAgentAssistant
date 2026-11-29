package com.rdagent.assistant.ui.installment

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.rdagent.assistant.R
import com.rdagent.assistant.ui.theme.Appearance
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@Composable
fun InstallmentDateField(
    label: String,
    epochDay: Long?,
    onDate: (Long?) -> Unit,
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = Appearance.screenInset),
) {
    var open by remember { mutableStateOf(false) }
    val interaction = remember { MutableInteractionSource() }
    LaunchedEffect(interaction) {
        interaction.interactions.collect { event ->
            if (event is PressInteraction.Release) {
                open = true
            }
        }
    }
    OutlinedTextField(
        value = epochDay?.let { LocalDate.ofEpochDay(it).toString() }.orEmpty(),
        onValueChange = {},
        readOnly = true,
        label = { Text(label) },
        leadingIcon = {
            Icon(
                Icons.Rounded.DateRange,
                contentDescription = stringResource(R.string.rd_account_choose_date),
            )
        },
        interactionSource = interaction,
        shape = Appearance.controlShape,
        modifier = modifier,
        singleLine = true,
    )
    if (open) {
        EpochDateDialog(
            label = label,
            initialEpochDay = epochDay,
            onDismiss = { open = false },
            onClear = {
                onDate(null)
                open = false
            },
            onDate = {
                onDate(it)
                open = false
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EpochDateDialog(
    label: String,
    initialEpochDay: Long?,
    onDismiss: () -> Unit,
    onClear: () -> Unit,
    onDate: (Long) -> Unit,
) {
    val state = rememberDatePickerState(
        initialSelectedDateMillis = initialEpochDay?.let(::epochDayToMillis),
    )
    val colors = DatePickerDefaults.colors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        titleContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        headlineContentColor = MaterialTheme.colorScheme.onSurface,
        weekdayContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        navigationContentColor = MaterialTheme.colorScheme.onSurface,
        selectedDayContainerColor = MaterialTheme.colorScheme.primary,
        selectedDayContentColor = MaterialTheme.colorScheme.onPrimary,
        todayContentColor = MaterialTheme.colorScheme.primary,
        todayDateBorderColor = MaterialTheme.colorScheme.primary,
        dayContentColor = MaterialTheme.colorScheme.onSurface,
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.padding(Appearance.screenInset),
        shape = Appearance.cardShape,
        tonalElevation = 0.dp,
        colors = colors,
        properties = DialogProperties(usePlatformDefaultWidth = true),
        confirmButton = {
            TextButton(
                onClick = {
                    state.selectedDateMillis?.let { onDate(millisToEpochDay(it)) }
                },
                shape = Appearance.controlShape,
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null)
                Spacer(Modifier.width(Appearance.relatedGap))
                Text(stringResource(R.string.customer_save))
            }
        },
        dismissButton = {
            Row {
                if (initialEpochDay != null) {
                    TextButton(onClick = onClear, shape = Appearance.controlShape) {
                        Icon(Icons.Rounded.Close, contentDescription = null)
                        Spacer(Modifier.width(Appearance.relatedGap))
                        Text(
                            text = stringResource(R.string.rd_account_clear_date),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                TextButton(onClick = onDismiss, shape = Appearance.controlShape) {
                    Text(stringResource(R.string.lock_biometric_cancel))
                }
            }
        },
    ) {
        DatePicker(
            state = state,
            colors = colors,
            title = {
                Text(
                    text = label,
                    modifier = Modifier.padding(
                        start = Appearance.screenInset,
                        end = Appearance.screenInset,
                        top = Appearance.screenInset,
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
        )
    }
}

private fun epochDayToMillis(day: Long): Long {
    return LocalDate.ofEpochDay(day).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
}

private fun millisToEpochDay(millis: Long): Long {
    return Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toEpochDay()
}
