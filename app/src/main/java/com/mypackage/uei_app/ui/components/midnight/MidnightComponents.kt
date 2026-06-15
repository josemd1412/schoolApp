package com.mypackage.uei_app.ui.components.midnight

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mypackage.uei_app.ui.theme.stitch.*

enum class BadgeType {
    NEW, PENDING, OVERDUE, COMPLETED, IN_PROGRESS, DELEGATED
}

@Composable
fun MidnightBadge(
    text: String,
    type: BadgeType,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor, borderColor) = when (type) {
        BadgeType.NEW -> Triple(
            MidnightColors.StatusNew.Background,
            MidnightColors.StatusNew.Color,
            MidnightColors.StatusNew.Border
        )
        BadgeType.PENDING -> Triple(
            MidnightColors.StatusPending.Background,
            MidnightColors.StatusPending.Color,
            MidnightColors.StatusPending.Border
        )
        BadgeType.OVERDUE -> Triple(
            MidnightColors.StatusOverdue.Background,
            MidnightColors.StatusOverdue.Color,
            MidnightColors.StatusOverdue.Border
        )
        BadgeType.COMPLETED -> Triple(
            MidnightColors.StatusCompleted.Background,
            MidnightColors.StatusCompleted.Color,
            MidnightColors.StatusCompleted.Border
        )
        BadgeType.IN_PROGRESS -> Triple(
            MidnightColors.StatusInProgress.Background,
            MidnightColors.StatusInProgress.Color,
            MidnightColors.StatusInProgress.Border
        )
        BadgeType.DELEGATED -> Triple(
            MidnightColors.StatusDelegated.Background,
            MidnightColors.StatusDelegated.Color,
            MidnightColors.StatusDelegated.Border
        )
    }

    Box(
        modifier = modifier
            .height(24.dp)
            .background(bgColor, RoundedCornerShape(12.dp))
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text.uppercase(),
            style = BadgeStyle,
            color = textColor,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun CodeComment(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MidnightColors.Primary.copy(alpha = 0.6f)
) {
    Text(
        text = "// $text",
        style = CodeCommentStyle,
        color = color,
        modifier = modifier
    )
}

@Composable
fun MidnightPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: (@Composable () -> Unit)? = null
) {
    val gradientBrush = Brush.linearGradient(
        colors = listOf(
            MidnightColors.Primary,
            MidnightColors.PrimaryContainer
        )
    )

    Button(
        onClick = onClick,
        modifier = modifier
            .height(56.dp)
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(MaterialTheme.midnightRadius.xl),
                spotColor = MidnightColors.Primary.copy(alpha = 0.24f)
            ),
        enabled = enabled,
        shape = RoundedCornerShape(MaterialTheme.midnightRadius.xl),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = MidnightColors.OnPrimary,
            disabledContainerColor = MidnightColors.SurfaceContainerLow,
            disabledContentColor = MidnightColors.OnSurfaceVariant.copy(alpha = 0.5f)
        ),
        contentPadding = PaddingValues(horizontal = 32.dp)
    ) {
        Box(
            modifier = if (enabled) Modifier
                .fillMaxSize()
                .background(gradientBrush) else Modifier
                .fillMaxSize()
                .background(Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                icon?.invoke()
                if (icon != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun MidnightSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: (@Composable () -> Unit)? = null
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(56.dp),
        enabled = enabled,
        shape = RoundedCornerShape(MaterialTheme.midnightRadius.xl),
        border = BorderStroke(
            2.dp,
            if (enabled) MidnightColors.OutlineVariant.copy(alpha = 0.2f)
            else MidnightColors.OutlineVariant.copy(alpha = 0.1f)
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.Transparent,
            contentColor = MidnightColors.OnSurface
        ),
        contentPadding = PaddingValues(horizontal = 32.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            icon?.invoke()
            if (icon != null) {
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun MidnightCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = MidnightColors.SurfaceContainer,
    elevation: Dp = 2.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val clickModifier = if (onClick != null) {
        Modifier.clickable { onClick() }
    } else Modifier

    Column(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = RoundedCornerShape(MaterialTheme.midnightRadius.xl),
                spotColor = Color.Black.copy(alpha = 0.2f)
            )
            .background(backgroundColor, RoundedCornerShape(MaterialTheme.midnightRadius.xl))
            .border(
                1.dp,
                MidnightColors.OutlineVariant.copy(alpha = 0.12f),
                RoundedCornerShape(MaterialTheme.midnightRadius.xl)
            )
            .then(clickModifier)
            .padding(MaterialTheme.midnightSpacing.space4),
        content = content
    )
}

@Composable
fun MidnightAvatar(
    initials: String,
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp
) {
    // Determinar si el color de fondo es oscuro o claro
    val luminance = (0.299f * color.red + 0.587f * color.green + 0.114f * color.blue)
    val textColor = if (luminance > 0.5f) Color.Black else Color.White

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(MaterialTheme.midnightRadius.lg))
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials.uppercase(),
            style = MaterialTheme.typography.titleMedium,
            color = textColor,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun MidnightTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    singleLine: Boolean = true,
    maxLines: Int = 1
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = if (label.isNotEmpty()) {
            {
                Text(
                    text = label.uppercase(),
                    style = MetadataStyle,
                    color = MidnightColors.OnSurfaceVariant
                )
            }
        } else null,
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = MidnightColors.OnSurfaceVariant.copy(alpha = 0.5f)
            )
        },
        modifier = modifier,
        singleLine = singleLine,
        maxLines = maxLines,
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
        textStyle = MaterialTheme.typography.bodyMedium
    )
}

@Composable
fun MidnightSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null,
    badge: String? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MidnightColors.OnSurface,
                fontWeight = FontWeight.Bold
            )
            if (badge != null) {
                Box(
                    modifier = Modifier
                        .background(
                            MidnightColors.SurfaceContainerHighest,
                            RoundedCornerShape(MidnightRadius.full)
                        )
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = badge,
                        style = MetadataStyle,
                        color = MidnightColors.Primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (actionText != null && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(
                    text = actionText,
                    style = MaterialTheme.typography.labelMedium,
                    color = MidnightColors.Primary.copy(alpha = 0.6f)
                )
            }
        }
    }
}

@Composable
fun NotificationDot(
    modifier: Modifier = Modifier,
    size: Dp = 8.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(50),
                spotColor = MidnightColors.Primary
            )
            .background(
                MidnightColors.Primary,
                RoundedCornerShape(50)
            )
    )
}

