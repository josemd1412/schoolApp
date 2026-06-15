package com.mypackage.uei_app.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mypackage.uei_app.ui.components.midnight.*
import com.mypackage.uei_app.ui.theme.stitch.*
import kotlinx.serialization.Serializable

@Serializable
data class NewUserScreen(
    val userId: String
)

@Composable
fun NewUser(
    onSubmit: (username: String) -> Boolean
) {
    var username by remember { mutableStateOf("") }
    var errorSubmitting by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightColors.SurfaceDim),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .padding(vertical = MaterialTheme.midnightSpacing.space8),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.midnightSpacing.space6)
        ) {
            // Icon
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(MaterialTheme.midnightRadius.xl))
                    .background(MidnightColors.Primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = "User",
                    tint = androidx.compose.ui.graphics.Color.White,
                    modifier = Modifier.size(50.dp)
                )
            }

            Spacer(modifier = Modifier.height(MaterialTheme.midnightSpacing.space2))

            // Title
            Text(
                text = "Configuración inicial",
                style = MaterialTheme.typography.displaySmall,
                color = MidnightColors.OnBackground,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Estás a un paso de comenzar. Cuéntanos cómo te llamas.",
                style = MaterialTheme.typography.bodyLarge,
                color = MidnightColors.OnSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = MaterialTheme.midnightSpacing.space4)
            )

            Spacer(modifier = Modifier.height(MaterialTheme.midnightSpacing.space2))

            // Card with form
            MidnightCard(
                backgroundColor = MidnightColors.SurfaceContainer,
                elevation = 4.dp
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(MaterialTheme.midnightSpacing.space4)
                ) {
                    Text(
                        text = "Nombre de usuario",
                        style = MaterialTheme.typography.titleLarge,
                        color = MidnightColors.OnSurface,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Este nombre será visible para otros miembros de tus equipos",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MidnightColors.OnSurfaceVariant.copy(alpha = 0.8f)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    MidnightTextField(
                        value = username,
                        onValueChange = {
                            username = it
                            errorSubmitting = false
                        },
                        label = "NOMBRE COMPLETO",
                        placeholder = "Ej: José Martínez",
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (errorSubmitting) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    MidnightColors.StatusOverdue.Background,
                                    RoundedCornerShape(MaterialTheme.midnightRadius.lg)
                                )
                                .padding(MaterialTheme.midnightSpacing.space3)
                        ) {
                            Text(
                                text = "⚠ Error al crear el perfil. Por favor, intenta de nuevo.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MidnightColors.StatusOverdue.Color,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // Requirements
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(
                                        if (username.length >= 3)
                                            MidnightColors.StatusCompleted.Color
                                        else
                                            MidnightColors.OutlineVariant,
                                        RoundedCornerShape(50)
                                    )
                            )
                            Text(
                                text = "Mínimo 3 caracteres",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (username.length >= 3)
                                    MidnightColors.StatusCompleted.Color
                                else
                                    MidnightColors.OnSurfaceVariant.copy(alpha = 0.6f)
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(
                                        if (username.isNotBlank())
                                            MidnightColors.StatusCompleted.Color
                                        else
                                            MidnightColors.OutlineVariant,
                                        RoundedCornerShape(50)
                                    )
                            )
                            Text(
                                text = "No puede estar vacío",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (username.isNotBlank())
                                    MidnightColors.StatusCompleted.Color
                                else
                                    MidnightColors.OnSurfaceVariant.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(MaterialTheme.midnightSpacing.space4))

            // Submit button
            MidnightPrimaryButton(
                text = if (isLoading) "Creando perfil..." else "Continuar →",
                onClick = {
                    isLoading = true
                    val success = onSubmit(username.trim())
                    errorSubmitting = success
                    isLoading = false
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = username.trim().length >= 3 && !isLoading
            )
        }

        // Footer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = MaterialTheme.midnightSpacing.space4),
            horizontalArrangement = Arrangement.Center
        ) {
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NewUserPreview() {
    MidnightArchitectTheme {
        NewUser(
            onSubmit = { false }
        )
    }
}
