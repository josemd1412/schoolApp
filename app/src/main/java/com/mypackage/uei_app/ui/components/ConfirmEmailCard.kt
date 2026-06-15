package com.mypackage.uei_app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mypackage.uei_app.ui.theme.appSpacing

@Composable
fun ConfirmEmailCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
){

    Card (
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(MaterialTheme.appSpacing.cardBorderWidth, MaterialTheme.colorScheme.outlineVariant ),
    ) {
        Column(
            modifier = Modifier
                .padding(MaterialTheme.appSpacing.cardPadding),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "Confirme su email",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Box(
                modifier = Modifier
                    .padding( 0.dp, MaterialTheme.appSpacing.sm, 0.dp, 0.dp )
            ){
                content()
            }
        }
    }
}