package com.mypackage.uei_app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mypackage.uei_app.ui.theme.appSpacing

@Composable
fun AppDefaultDisplaySection(
    title: String,
    innerPadding: Dp,
    extPadding : Dp,
    titleContentPadding: Dp,
    width: Float = 1.0f,
    height: Float = 1.0f,
    onClick: () -> Unit = {},
    content: @Composable () -> Unit
){
    Card(
        modifier = Modifier
            .padding(extPadding)
            .fillMaxWidth(width)
            .fillMaxHeight(height),
        colors = CardDefaults.cardColors(
            MaterialTheme.colorScheme.surface
        ),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(MaterialTheme.appSpacing.cardBorderWidth, MaterialTheme.colorScheme.outline),
        onClick = onClick
    ){

        Text(
            modifier = Modifier
                .padding(innerPadding,innerPadding,innerPadding,titleContentPadding)
                .fillMaxWidth(),
            text = title,
            style = MaterialTheme.typography.titleMedium
        )
        Box(
            modifier = Modifier
                .padding(
                innerPadding,0.dp,innerPadding ,innerPadding
                )
                .fillMaxSize()
        ){
            content()
        }
    }
}
