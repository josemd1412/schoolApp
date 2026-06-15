package com.mypackage.uei_app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.mypackage.uei_app.ui.theme.appSpacing


@Composable
fun EmptyCard(
    height : Float = 1.0f,
    width : Float = 1.0f,
    content : @Composable () -> Unit
){
    Card(
        modifier = Modifier
            .fillMaxHeight(height)
            .fillMaxWidth(width),
        colors = CardDefaults.cardColors(
            MaterialTheme.colorScheme.background
        ),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(MaterialTheme.appSpacing.cardBorderWidth, MaterialTheme.colorScheme.outline)
    ){
        Box(
            modifier = Modifier
                .padding(MaterialTheme.appSpacing.cardPadding)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ){
            content()
        }
    }
}