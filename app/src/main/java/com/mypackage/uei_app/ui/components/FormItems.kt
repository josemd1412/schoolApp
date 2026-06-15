package com.mypackage.uei_app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mypackage.uei_app.ui.theme.appSpacing
import java.time.Instant
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormTextFieldItem(
    label : String,
    isOptional: Boolean,
    onItemValueChange: (String) -> Unit
){
    var input by remember { mutableStateOf("") }
    Row(
        modifier = Modifier.Companion.fillMaxWidth(),
        verticalAlignment = Alignment.Companion.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            modifier = Modifier.Companion.weight(1f),
            text = label,
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.Companion.width(MaterialTheme.appSpacing.xs))
        OutlinedTextField(
            modifier = Modifier.Companion
                .weight(2f),
            onValueChange = {
                input = it
                onItemValueChange(it)
            },

            value = input,
            label = {
                Text(
                    text = if (isOptional) "Opcional" else "Obligatorio",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.surfaceBright
                )
            }
        )
    }
}

@Composable
fun FormMultilineTextFieldItem(
    label: String,
    isOptional: Boolean,
    onItemValueChange: (String) -> Unit
) {
    var input by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.appSpacing.sm)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        OutlinedTextField(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
            value = input,
            onValueChange = {
                input = it
                onItemValueChange(it)
            },
            label = {
                Text(
                    text = if (isOptional) "Opcional" else "Obligatorio",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.surfaceBright
                )
            },
            placeholder = {
                Text(
                    text = "Escribe aquí...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            },
            maxLines = 6,
            minLines = 4,
            textStyle = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
fun FormTagFieldItem(
    onItemValueChange: (String,String) -> Unit,
    onDeleteClick: () -> Unit
){
    var input1 by remember { mutableStateOf("") }
    var input2 by remember { mutableStateOf("") }
    Row(
        modifier = Modifier.Companion.fillMaxWidth(),
        verticalAlignment = Alignment.Companion.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        OutlinedTextField(
            modifier = Modifier.Companion
                .weight(2f),
            onValueChange = {
                input1 = it
                onItemValueChange(input1,input2)
            },

            value = input1,
            label = {
                Text(
                    text = "Nombre" ,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.surfaceBright
                )
            }
        )
        Spacer(modifier = Modifier.width(MaterialTheme.appSpacing.xs))
        OutlinedTextField(
            modifier = Modifier
                .weight(2f),
            onValueChange = {
                input2 = it
                onItemValueChange(input1,input2)
            },

            value = input2,
            label = {
                Text(
                    text = "Valor",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.surfaceBright
                )
            }
        )
        Spacer(modifier = Modifier.width(MaterialTheme.appSpacing.xs))
        Button(
            modifier = Modifier.weight(1f),
            onClick = onDeleteClick
        ){
            Icon( imageVector = Icons.Default.Delete, contentDescription = "Borrar etiqueta")
        }
    }
}

@Composable
fun <T> FormMultipleItemsSelect(
    label : String,
    options : List<T>,
    itemLabel: (T) -> String,
    onOptionSelected : (T) -> Unit
){
    var expanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.Companion.fillMaxWidth(),
        verticalAlignment = Alignment.Companion.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            modifier = Modifier.Companion.weight(1f),
            text = label,
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.Companion.width(MaterialTheme.appSpacing.xs))
        AppDropdownMenu(
            modifier = Modifier.weight(2f),
            items = options,
            onOptionClick = onOptionSelected,
            defaultValue = null,
            label = itemLabel
        )
    }

}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormDateFieldItem(
    label : String,
    isOptional: Boolean,
    onDateSelected: (Long) -> Unit
){
    var displayDate by remember { mutableStateOf("") }
    var showingTimePicker by remember { mutableStateOf(false) }

    var showDialog by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = System.currentTimeMillis()
    )
    val timePickerState = rememberTimePickerState(initialHour = 23, initialMinute = 59,is24Hour = true)

    Row(
        modifier = Modifier.Companion.fillMaxWidth(),
        verticalAlignment = Alignment.Companion.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            modifier = Modifier.Companion.weight(1f),
            text = label,
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.Companion.width(MaterialTheme.appSpacing.xs))

        OutlinedTextField(
            modifier = Modifier.Companion.weight(2f),
            value = displayDate,
            onValueChange = {},
            readOnly = true,
            label = { Text(if (isOptional) "Opcional" else "Obligatorio") },
            trailingIcon = {
                IconButton(onClick = { showDialog = true }) {
                    Icon(Icons.Default.DateRange, contentDescription = "Pick date")
                }
            }
        )

        if (showDialog) {
            DatePickerDialog(
                onDismissRequest = { showDialog = false },
                confirmButton = {
                    TextButton(onClick = {

                        datePickerState.selectedDateMillis?.let { date ->

                            val utcMillis = LocalDateTime.of(
                                Instant.ofEpochMilli(date)
                                    .atZone(ZoneOffset.UTC)
                                    .toLocalDate(),
                                LocalTime.of(
                                    timePickerState.hour,
                                    timePickerState.minute
                                )
                            ).atZone(ZoneId.systemDefault())
                                .toInstant()
                                .toEpochMilli()

                            val formattedDate = Instant.ofEpochMilli(utcMillis)
                                .atZone(ZoneId.systemDefault())
                                .format(DateTimeFormatter.ofPattern(
                                    if(timePickerState.hour == 0 && timePickerState.minute == 0 ) "yyyy-MM-dd" else "yyyy-MM-dd HH:mm"
                                ))

                            displayDate = formattedDate

                            onDateSelected(utcMillis)
                        }
                        showDialog = false

                    }) { Text(if (showingTimePicker) "OK" else "Next") }
                },
                dismissButton = {
                    TextButton(onClick = {
                        if (showingTimePicker) {
                            // go back to date, or skip time
                            showingTimePicker = false
                        } else {
                            showDialog = false
                        }
                    }) { Text("Cancel") }
                }
            ) {


                LazyColumn(
                    modifier = Modifier.Companion
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.Companion.CenterHorizontally
                ) {
                    item {
                        DatePicker(state = datePickerState)
                    }
                    item {
                        HorizontalDivider()
                    }
                    item {
                        Spacer(modifier = Modifier.Companion.height(MaterialTheme.appSpacing.md))
                        Text(
                            text = "Hora (opcional)",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.Companion // label for clarity
                        )
                        Spacer(modifier = Modifier.Companion.height(MaterialTheme.appSpacing.md))
                        TimeInput(state = timePickerState)

                    }
                }
            }
        }
    }
}