package com.mypackage.uei_app.ui.miscellaneous

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mypackage.uei_app.ui.screens.app.HomeScreen
import com.mypackage.uei_app.ui.screens.app.InvitationsScreen
import com.mypackage.uei_app.ui.screens.app.PersonalTasksScreen
import com.mypackage.uei_app.ui.screens.app.ProfileScreen
import com.mypackage.uei_app.ui.screens.app.TeamScreen
import com.mypackage.uei_app.ui.theme.appSpacing

@Composable
fun AppNavigationDrawer(
    onDrawerItemClick: (Any) -> Unit,
    onLogout: () -> Unit
){
    ModalDrawerSheet(
        modifier = Modifier.statusBarsPadding(),
        drawerContainerColor = MaterialTheme.colorScheme.primaryContainer
    ) {
        NavigationDrawerItem(
            label = {
                Row{
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = "Pagina principal"
                    )
                    Spacer( modifier = Modifier.width(MaterialTheme.appSpacing.md))
                    Text(
                        text="Inicio",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            },
            selected = false,
            onClick = {
                onDrawerItemClick(HomeScreen)
            }
        )
        NavigationDrawerItem(
            label = {
                Row{
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = "Mis tareas"
                    )
                    Spacer( modifier = Modifier.width(MaterialTheme.appSpacing.md))
                    Text(
                        text = "Mis tareas",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            },
            selected = false,
            onClick = { onDrawerItemClick(PersonalTasksScreen) }
        )
        NavigationDrawerItem(
            label = {
                Row{
                    Icon(
                        imageVector = Icons.Default.AccountBox,
                        contentDescription = "Equipos"
                    )
                    Spacer( modifier = Modifier.width(MaterialTheme.appSpacing.md))
                    Text(
                        text = "Equipos",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            },
            selected = false,
            onClick = { onDrawerItemClick(TeamScreen) }
        )
        NavigationDrawerItem(
            label = {
                Row{
                    Icon(
                        imageVector = Icons.Default.Mail,
                        contentDescription = "Invitaciones"
                    )
                    Spacer( modifier = Modifier.width(MaterialTheme.appSpacing.md))
                    Text(
                        text = "Invitaciones",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            },
            selected = false,
            onClick = { onDrawerItemClick(InvitationsScreen) }
        )
        NavigationDrawerItem(
            label = {
                Row{
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar sesión"
                    )
                    Spacer( modifier = Modifier.width(MaterialTheme.appSpacing.md))
                    Text(
                        text = "Cerrar sesión",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            },
            selected = false,
            onClick = onLogout
        )

    }
}