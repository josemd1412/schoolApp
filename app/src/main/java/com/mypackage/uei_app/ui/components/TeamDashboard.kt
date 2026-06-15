package com.mypackage.uei_app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.mypackage.uei_app.ui.theme.appSpacing

/*Note: T is supposed to be a Team type*/
@Composable
fun <T> TeamDashboard(
    modifier: Modifier,
    teams : List<T>,
    onTeamClick: (T) -> Unit,
    label : (T) -> String
){
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(MaterialTheme.appSpacing.cardBorderWidth, MaterialTheme.colorScheme.outline)
    ){

        LazyColumn(
            modifier = Modifier.fillMaxSize()
                .padding(MaterialTheme.appSpacing.md),
        ){
            items(teams){ team ->
                TeamItem(team, onItemClick = {onTeamClick(team)}, label = label)
            }
        }
    }
}

@Composable
fun <T> TeamItem(
    team: T,
    label : (T) -> String,
    onItemClick : () -> Unit
){
    val taskStatusColor = MaterialTheme.colorScheme.outline

    Card (
        modifier = Modifier
            .fillMaxWidth()
            .padding(MaterialTheme.appSpacing.md,MaterialTheme.appSpacing.xs),
        shape = MaterialTheme.shapes.small,
        colors = CardDefaults.cardColors(
            MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(MaterialTheme.appSpacing.cardBorderWidth, taskStatusColor),
        onClick = onItemClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MaterialTheme.appSpacing.xs),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.SpaceEvenly
        ){
            Row (
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MaterialTheme.appSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Text(
                    modifier = Modifier.weight(1f),
                    text = "Nombre:",
                    style = MaterialTheme.typography.labelMedium
                )
                Spacer( modifier = Modifier.width(MaterialTheme.appSpacing.sm) )
                Text(
                    modifier = Modifier.weight(3f),
                    text = label(team),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

    }
}