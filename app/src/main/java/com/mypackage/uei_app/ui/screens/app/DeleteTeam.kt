package com.mypackage.uei_app.ui.screens.app


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mypackage.uei_app.data.models.Team
import com.mypackage.uei_app.data.models.TeamInfo
import com.mypackage.uei_app.ui.theme.UEIAppTheme
import kotlinx.serialization.Serializable


@Serializable
data class DeleteTeamScreen(
    val teamId: String
)


@Composable
fun DeleteTeam(
    paddingValues: PaddingValues,
    team : Team,
    onConfirmDelete: (team : Team) -> Unit,
    onCancel: () -> Unit
) {
    var confirmationStep by remember { mutableStateOf(1) }
    var confirmationText by remember { mutableStateOf("") }
    val requiredText = "Eliminar equipo"
    val isTextValid = confirmationText == requiredText


    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .padding(paddingValues)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Icono de advertencia
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = "Advertencia",
                modifier = Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.error
            )


            Spacer(modifier = Modifier.height(24.dp))


            // Título
            Text(
                text = if (confirmationStep == 1) "¿Estás seguro?" else "Confirmación final",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )


            Spacer(modifier = Modifier.height(16.dp))


            // Tarjeta de información del equipo
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Equipo a eliminar:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = team.info.teamName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }


            Spacer(modifier = Modifier.height(24.dp))


            // Contenido según el paso de confirmación
            when (confirmationStep) {
                1 -> {
                    // Primera confirmación
                    Text(
                        text = "Esta acción eliminará permanentemente el equipo y todas sus tareas compartidas.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )


                    Spacer(modifier = Modifier.height(8.dp))


                    Text(
                        text = "Esta operación no se puede deshacer.",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )


                    Spacer(modifier = Modifier.height(32.dp))


                    // Botones de primera confirmación
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onCancel,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Cancelar")
                        }


                        Button(
                            onClick = { confirmationStep = 2 },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Continuar")
                        }
                    }
                }


                2 -> {
                    // Segunda confirmación - Escribir texto
                    Text(
                        text = "Para confirmar la eliminación, escribe exactamente:",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )


                    Spacer(modifier = Modifier.height(16.dp))


                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        Text(
                            text = requiredText,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(16.dp),
                            letterSpacing = 1.sp
                        )
                    }


                    Spacer(modifier = Modifier.height(24.dp))


                    // Campo de texto para confirmación
                    OutlinedTextField(
                        value = confirmationText,
                        onValueChange = { confirmationText = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Escribe aquí...") },
                        isError = confirmationText.isNotEmpty() && !isTextValid,
                        supportingText = {
                            if (confirmationText.isNotEmpty() && !isTextValid) {
                                Text(
                                    text = "El texto no coincide exactamente",
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = if (isTextValid)
                                MaterialTheme.colorScheme.error
                            else
                                MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )


                    Spacer(modifier = Modifier.height(32.dp))


                    // Botones de segunda confirmación
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { confirmationStep = 1 },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Atrás")
                        }


                        Button(
                            onClick = { onConfirmDelete(team) },
                            modifier = Modifier.weight(1f),
                            enabled = isTextValid,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Eliminar equipo")
                        }
                    }
                }
            }
        }
    }
}


// ────────────────────────────────────────────────────────────
// PREVIEWS
// ────────────────────────────────────────────────────────────

/*
@Preview(
    name = "Delete Team - Step 1 (Light)",
    showBackground = true,
    showSystemUi = true
)

@Composable
private fun DeleteTeamPreview_Step1_Light() {
    UEIAppTheme(darkTheme = false) {
        DeleteTeam(
            paddingValues = PaddingValues(0.dp),
            teamId = "team123",
            teamName = "Proyecto Final - Ingeniería",
            onConfirmDelete = {t,u ->},
            users = emptyList(),
            onCancel = {}
        )
    }
}


@Preview(
    name = "Delete Team - Step 1 (Dark)",
    showBackground = true,
    showSystemUi = true,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun DeleteTeamPreview_Step1_Dark() {
    UEIAppTheme(darkTheme = true) {
        DeleteTeam(
            paddingValues = PaddingValues(0.dp),
            teamId = "team123",
            teamName = "Proyecto Final - Ingeniería",
            onConfirmDelete = {t,u ->},
            onCancel = {},
            users = emptyList()
        )
    }
}
*/