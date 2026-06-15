package com.mypackage.uei_app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mypackage.uei_app.data.models.Tag

@Composable
fun <T> SharedTaskForm(
    modifier: Modifier = Modifier,
    users: List<T>,
    userLabel: (T) -> String,
    onNameFieldChange: (String) -> Unit,
    onDescriptionFieldChange: (String) -> Unit,
    onSelectedUserChange: (T) -> Unit,
    onSelectedDateChange: (Long) -> Unit,
    onTagDataChange: (List<Tag>) -> Unit
) {
    val tags = remember { mutableStateListOf<Tag>() }
    Column(
        modifier = modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        FormSectionContainer {
            FormTextFieldItem(
                label = "Nombre",
                isOptional = false,
                onItemValueChange = onNameFieldChange
            )
        }

        FormSectionContainer {
            FormMultilineTextFieldItem(
                label = "Descripción",
                isOptional = true,
                onItemValueChange = onDescriptionFieldChange
            )
        }

        FormSectionContainer {
            FormDateFieldItem(
                label = "Fecha fin",
                isOptional = false,
                onDateSelected = onSelectedDateChange
            )
        }



        FormSectionContainer {
            FormMultipleItemsSelect(
                label = "Delegar a",
                options = users,
                itemLabel = userLabel,
                onOptionSelected = onSelectedUserChange
            )
        }

        HorizontalDivider()

        FormSectionContainer{
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                tags.forEach { tag ->
                    FormTagFieldItem(
                        onItemValueChange = { key, value ->
                            tag.tagName = key
                            tag.tagValue = value
                            onTagDataChange(tags)
                        },
                        onDeleteClick = {
                            tags.remove(tag)
                            onTagDataChange(tags)
                        }
                    )
                }
                Button(
                    onClick = {
                        tags.add(Tag("", ""))
                        onTagDataChange(tags)
                    }
                ) {
                    Text("Añadir etiqueta")
                }
            }
        }
    }
}

@Composable
private fun FormSectionContainer(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.10f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            content()
        }
    }
}
