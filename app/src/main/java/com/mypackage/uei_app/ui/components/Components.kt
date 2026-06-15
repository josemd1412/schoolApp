package com.mypackage.uei_app.ui.components

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ─────────────────────────────────────────────────────────────────
// AVATAR  (iniciales sobre fondo de color)
// ─────────────────────────────────────────────────────────────────
@Composable
fun Avatar(
    initials: String,
    bgColor: Color,
    textColor: Color,
    size: Dp = 44.dp,
    cornerRadius: Dp = 12.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            color = textColor,
            fontSize = (size.value * 0.3).sp,
            fontWeight = FontWeight.Black
        )
    }
}

// ─────────────────────────────────────────────────────────────────
// ROLE TAG  (Admin / Responsable / estado de tarea)
// ─────────────────────────────────────────────────────────────────
@Composable
fun RoleTag(
    text: String,
    bgColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .padding(horizontal = 9.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.2.sp
        )
    }
}

// Helper functions para estados de tarea
fun getTaskStatusLabel(status: String) = when (status.uppercase()) {
    "PENDING", "TODO"   -> "Pendiente"
    "IN_PROGRESS", "DOING" -> "En progreso"
    "DONE", "COMPLETED" -> "Completada"
    "OVERDUE"   -> "Vencida"
    else -> status
}

fun getTaskStatusColors(status: String): Pair<Color, Color> = when (status.uppercase()) {
    "PENDING", "TODO"   -> Color(0xFFFFF0DC) to Color(0xFF8C4E00)
    "IN_PROGRESS", "DOING" -> Color(0xFFE4EDF9) to Color(0xFF1452A8)
    "DONE", "COMPLETED" -> Color(0xFFE3F4EC) to Color(0xFF157A42)
    "OVERDUE"   -> Color(0xFFFCECEA) to Color(0xFFB82018)
    else -> Color(0xFFE8ECF7) to Color(0xFF5C6E90)
}

// ─────────────────────────────────────────────────────────────────
// HERO CHECKBOX  (grande, visible, accesible)
// ─────────────────────────────────────────────────────────────────
@Composable
fun HeroCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val bgColor    = if (checked) Color(0xFF157A42) else MaterialTheme.colorScheme.surface
    val borderColor= if (checked) Color(0xFF157A42) else Color(0xFFA8B4D0)

    Box(
        modifier = modifier
            .size(38.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(bgColor)
            .border(3.dp, borderColor, RoundedCornerShape(9.dp))
            .clickable(enabled = enabled) { onCheckedChange(!checked) },
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Completada",
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────
// STRIPED CARD - Card genérico con franja lateral de color
// ─────────────────────────────────────────────────────────────────
@Composable
fun StripedCard(
    stripeColor: Color,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val cardModifier = modifier.fillMaxWidth()

    Card(
        onClick = onClick ?: {},
        modifier = if (onClick != null) cardModifier else cardModifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row {
            // Franja lateral de color
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(stripeColor)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                content = content
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────
// SECTION LABEL
// ─────────────────────────────────────────────────────────────────
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        letterSpacing = 1.5.sp,
        modifier = modifier
    )
}

// ─────────────────────────────────────────────────────────────────
// INFO BANNER
// ─────────────────────────────────────────────────────────────────
@Composable
fun InfoBanner(
    text: String,
    icon: ImageVector,
    bgColor: Color = MaterialTheme.colorScheme.primaryContainer,
    borderColor: Color = MaterialTheme.colorScheme.primary,
    textColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val base = modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .background(bgColor)
        .border(1.5.dp, borderColor, RoundedCornerShape(14.dp))
        .padding(12.dp, 12.dp)

    Row(
        modifier = if (onClick != null) base.clickable { onClick() } else base,
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, contentDescription = null, tint = textColor, modifier = Modifier.size(20.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = textColor, lineHeight = 20.sp)
    }
}

// ─────────────────────────────────────────────────────────────────
// SUMMARY CHIP  (números grandes en home)
// ─────────────────────────────────────────────────────────────────
@Composable
fun SummaryChip(
    count: Int,
    label: String,
    bgColor: Color = MaterialTheme.colorScheme.primaryContainer,
    numberColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "$count",
            fontSize = 24.sp,
            fontWeight = FontWeight.Black,
            color = numberColor,
            lineHeight = 28.sp
        )
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            color = numberColor,
            letterSpacing = 0.3.sp
        )
    }
}

// ─────────────────────────────────────────────────────────────────
// PRIMARY BUTTON
// ─────────────────────────────────────────────────────────────────
@Composable
fun UEIPrimaryButton(
    text: String,
    onClick: () -> Unit,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary
        )
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
    }
}

// ─────────────────────────────────────────────────────────────────
// GHOST BUTTON (Secondary)
// ─────────────────────────────────────────────────────────────────
@Composable
fun UEISecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Text(text, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
    }
}