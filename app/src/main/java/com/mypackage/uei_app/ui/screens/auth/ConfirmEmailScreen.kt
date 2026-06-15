package com.mypackage.uei_app.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mypackage.uei_app.ui.components.midnight.*
import com.mypackage.uei_app.ui.theme.stitch.*
import kotlinx.serialization.Serializable

@Serializable
data class ConfirmEmailScreen(
    val email: String
)

@Composable
fun ConfirmEmail(
    email: String,
    onRetry: (String) -> Unit
) {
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
                    .background(MidnightColors.SurfaceContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Email,
                    contentDescription = "Email",
                    tint = MidnightColors.Primary,
                    modifier = Modifier.size(50.dp)
                )
            }

            Spacer(modifier = Modifier.height(MaterialTheme.midnightSpacing.space2))

            // Title
            Text(
                text = "Verifica tu email",
                style = MaterialTheme.typography.displaySmall,
                color = MidnightColors.OnBackground,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )


            Spacer(modifier = Modifier.height(MaterialTheme.midnightSpacing.space2))

            // Card with instructions
            MidnightCard(
                backgroundColor = MidnightColors.SurfaceContainer,
                elevation = 4.dp
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(MaterialTheme.midnightSpacing.space4)
                ) {
                    Text(
                        text = "Revisa tu bandeja de entrada",
                        style = MaterialTheme.typography.titleLarge,
                        color = MidnightColors.OnSurface,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Se ha enviado un correo con un link de verificación a:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MidnightColors.OnSurfaceVariant
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                MidnightColors.SurfaceContainerLow,
                                RoundedCornerShape(MaterialTheme.midnightRadius.lg)
                            )
                            .padding(MaterialTheme.midnightSpacing.space3)
                    ) {
                        Text(
                            text = email,
                            style = MaterialTheme.typography.titleMedium,
                            color = MidnightColors.Primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    HorizontalDivider(
                        color = MidnightColors.OutlineVariant.copy(alpha = 0.2f)
                    )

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
                                        MidnightColors.Primary,
                                        RoundedCornerShape(50)
                                    )
                            )
                            Text(
                                text = "Abre el correo desde este mismo dispositivo",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MidnightColors.OnSurface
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
                                        MidnightColors.Primary,
                                        RoundedCornerShape(50)
                                    )
                            )
                            Text(
                                text = "Haz clic en el link de verificación",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MidnightColors.OnSurface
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
                                        MidnightColors.Primary,
                                        RoundedCornerShape(50)
                                    )
                            )
                            Text(
                                text = "Serás redirigido automáticamente",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MidnightColors.OnSurface
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(MaterialTheme.midnightSpacing.space4))

            // Retry button
            MidnightSecondaryButton(
                text = "Reenviar correo",
                onClick = { onRetry(email) },
                modifier = Modifier.fillMaxWidth(),
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = null
                    )
                }
            )

            // Help text
            Text(
                text = "¿No recibiste el correo? Revisa tu carpeta de spam o correo no deseado",
                style = MaterialTheme.typography.bodySmall,
                color = MidnightColors.OnSurfaceVariant.copy(alpha = 0.6f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = MaterialTheme.midnightSpacing.space4)
            )
        }

        // Footer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = MaterialTheme.midnightSpacing.space4),
            horizontalArrangement = Arrangement.spacedBy(
                MaterialTheme.midnightSpacing.space6,
                Alignment.CenterHorizontally
            )
        ) {
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ConfirmEmailPreview() {
    MidnightArchitectTheme {
        ConfirmEmail(
            email = "usuario@ejemplo.com",
            onRetry = {}
        )
    }
}
