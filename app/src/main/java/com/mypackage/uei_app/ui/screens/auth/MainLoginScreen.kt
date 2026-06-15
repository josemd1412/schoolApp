package com.mypackage.uei_app.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mypackage.uei_app.ui.components.midnight.*
import com.mypackage.uei_app.ui.theme.stitch.*
import kotlinx.serialization.Serializable

@Serializable
object MainLoginScreen

@Composable
fun MainLogin(
    onLogin: (email: String) -> Unit,
    onGoogleSignIn: () -> Unit
) {
    var email by remember { mutableStateOf("") }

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
            // Logo
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(MaterialTheme.midnightRadius.xl))
                    .background(MidnightColors.Primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Email,
                    contentDescription = "Logo",
                    tint = Color.White,
                    modifier = Modifier.size(40.dp)
                )
            }

            Spacer(modifier = Modifier.height(MaterialTheme.midnightSpacing.space2))

            // Title
            Text(
                text = "UEI Workspace",
                style = MaterialTheme.typography.displaySmall,
                color = MidnightColors.OnBackground,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(MaterialTheme.midnightSpacing.space4))

            // Email Input
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "WORK EMAIL",
                    style = MetadataStyle,
                    color = MidnightColors.OnSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Email,
                                contentDescription = null,
                                tint = MidnightColors.OnSurfaceVariant.copy(alpha = 0.5f)
                            )
                            Text(
                                text = "name@company.com",
                                color = MidnightColors.OnSurfaceVariant.copy(alpha = 0.5f)
                            )
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(MaterialTheme.midnightRadius.lg),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MidnightColors.SurfaceContainerHigh,
                        unfocusedContainerColor = MidnightColors.SurfaceContainerLow,
                        focusedBorderColor = MidnightColors.Primary,
                        unfocusedBorderColor = MidnightColors.OutlineVariant.copy(alpha = 0.2f),
                        focusedTextColor = MidnightColors.OnSurface,
                        unfocusedTextColor = MidnightColors.OnSurface,
                        cursorColor = MidnightColors.Primary
                    ),
                    textStyle = MaterialTheme.typography.bodyLarge
                )
            }

            // Login Button
            MidnightSecondaryButton(
                text = "Entrar →",
                onClick = { onLogin(email) },
                modifier = Modifier.fillMaxWidth()
            )

            // Divider
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = MidnightColors.OutlineVariant.copy(alpha = 0.3f)
                )
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = MidnightColors.OutlineVariant.copy(alpha = 0.3f)
                )
            }

            // Google Sign In
            MidnightPrimaryButton(
                text = "Ingresar con Google",
                onClick = onGoogleSignIn,
                modifier = Modifier.fillMaxWidth(),
                icon = {
                    Text("G", fontWeight = FontWeight.Bold)
                }
            )

            Spacer(modifier = Modifier.height(MaterialTheme.midnightSpacing.space6))

            // Social proof
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(3) { index ->
                    MidnightAvatar(
                        initials = "U${index + 1}",
                        color = MidnightColors.AvatarColors.all[index],
                        size = 32.dp
                    )
                }
                Column {
                    Text(
                        text = "JOIN +2,400",
                        style = MetadataStyle,
                        color = MidnightColors.OnSurfaceVariant.copy(alpha = 0.6f),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "USUARIOS",
                        style = MetadataStyle,
                        color = MidnightColors.OnSurfaceVariant.copy(alpha = 0.6f),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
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
            Text(
                text = "PRIVACY",
                style = MetadataStyle,
                color = MidnightColors.OnSurfaceVariant.copy(alpha = 0.4f)
            )
            Text(
                text = "TERMS",
                style = MetadataStyle,
                color = MidnightColors.OnSurfaceVariant.copy(alpha = 0.4f)
            )
            Text(
                text = "V2.4.0_STABLE",
                style = MetadataStyle,
                color = MidnightColors.OnSurfaceVariant.copy(alpha = 0.4f)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainLoginPreview() {
    MidnightArchitectTheme {
        MainLogin(
            onLogin = {},
            onGoogleSignIn = {}
        )
    }
}
