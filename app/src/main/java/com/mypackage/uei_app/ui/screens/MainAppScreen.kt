package com.mypackage.uei_app.ui.screens
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.mypackage.uei_app.UEIApplication
import com.mypackage.uei_app.data.models.SharedTask
import com.mypackage.uei_app.data.models.SharedTaskStatus
import com.mypackage.uei_app.data.models.Team
import com.mypackage.uei_app.ui.miscellaneous.AppScaffold
import com.mypackage.uei_app.ui.screens.app.AddUserToTeam
import com.mypackage.uei_app.ui.screens.app.AddUserToTeamScreen
import com.mypackage.uei_app.ui.screens.app.DashTaskUser
import com.mypackage.uei_app.ui.screens.app.DashTaskUserScreen
import com.mypackage.uei_app.ui.screens.app.DeleteTeam
import com.mypackage.uei_app.ui.screens.app.DeleteTeamScreen
import com.mypackage.uei_app.ui.screens.app.Home
import com.mypackage.uei_app.ui.screens.app.HomeScreen
import com.mypackage.uei_app.ui.screens.app.Invitations
import com.mypackage.uei_app.ui.screens.app.InvitationsScreen
import com.mypackage.uei_app.ui.screens.app.Profile
import com.mypackage.uei_app.ui.screens.app.ProfileScreen
import com.mypackage.uei_app.ui.screens.app.NewPersonalTask
import com.mypackage.uei_app.ui.screens.app.NewPersonalTaskScreen
import com.mypackage.uei_app.ui.screens.app.NewSharedTask
import com.mypackage.uei_app.ui.screens.app.NewSharedTaskScreen
import com.mypackage.uei_app.ui.screens.app.NewTeam
import com.mypackage.uei_app.ui.screens.app.NewTeamScreen
import com.mypackage.uei_app.ui.screens.app.PersonalTasks
import com.mypackage.uei_app.ui.screens.app.PersonalTasksScreen
import com.mypackage.uei_app.ui.screens.app.RemoveUserFromTeam
import com.mypackage.uei_app.ui.screens.app.RemoveUserFromTeamScreen
import com.mypackage.uei_app.ui.screens.app.TeamScreen
import com.mypackage.uei_app.ui.screens.app.TeamTasks
import com.mypackage.uei_app.ui.screens.app.TeamTasksScreen
import com.mypackage.uei_app.ui.screens.app.Teams
import com.mypackage.uei_app.ui.viewmodels.SessionViewModel
import com.mypackage.uei_app.ui.viewmodels.TeamViewModel
import com.mypackage.uei_app.ui.viewmodels.TeamViewModelFactory
import com.mypackage.uei_app.ui.viewmodels.UserViewModel
import com.mypackage.uei_app.ui.viewmodels.UserViewModelFactory
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
object MainAppScreen

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MainApp(
    rootNavController : NavController,
    sessionViewModel: SessionViewModel,
    userId: String,
    isDarkTheme: Boolean = false,
    onThemeToggle: () -> Unit = {}
){
    val appNavController = rememberNavController()
    val scope = rememberCoroutineScope()

    val userViewModel : UserViewModel = viewModel(
        factory = UserViewModelFactory( LocalContext.current.applicationContext as UEIApplication, userId )
    )

    val teamViewModel : TeamViewModel = viewModel(
        factory = TeamViewModelFactory(LocalContext.current.applicationContext as UEIApplication)
    )

    //set user info inside dataviewModel. It will pull all data about the user
    val userState by userViewModel.user.collectAsStateWithLifecycle()
    val teamState by teamViewModel.team.collectAsStateWithLifecycle()
    val userIndex by userViewModel.userIndex.collectAsStateWithLifecycle()
    val userInvitations by userViewModel.userInvitations.collectAsStateWithLifecycle()

    println(userIndex)

    // Pager state para las 4 pantallas principales: Home(0), PersonalTasks(1), Teams(2), Profile(3)
    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { 4 }
    )

    AppScaffold(
        navController = appNavController,
        invitationCount = userInvitations.size,
        pagerState = pagerState,
        onPageSelected = { page ->
            scope.launch {
                pagerState.animateScrollToPage(page)
            }
        },
        isDarkTheme = isDarkTheme,
        onThemeToggle = onThemeToggle,
        onCreatePersonalTask = {
            appNavController.navigate(NewPersonalTaskScreen){
                popUpTo(HomeScreen){
                    inclusive = false
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = appNavController,
            startDestination = HomeScreen
        ){
            // Las 4 pantallas principales ahora están en el HorizontalPager
            composable<HomeScreen>{
                HorizontalPager(
                    state = pagerState,
                    userScrollEnabled = true
                ) { page ->
                    when (page) {
                        0 -> Home(
                            paddingValues = padding,
                            userState = userState,
                            teamState = teamState,
                            onPersonalTaskSectionClick = {
                                scope.launch {
                                    pagerState.animateScrollToPage(1)
                                }
                            },
                            onSharedTaskSectionClick = {
                                scope.launch {
                                    pagerState.animateScrollToPage(2)
                                }
                            },
                            onPersonalTaskChecked = { println("clicked personal task")
                                userViewModel.onPersonalTaskChecked(it.taskId) },
                            onSharedTaskChecked =  { userId, team, task->
                                if(task.sharedTaskStatus == SharedTaskStatus.PENDING || task.sharedTaskStatus == SharedTaskStatus.OUT_OF_TIME ){
                                    teamViewModel.onMakeDoneRequestOfSharedTask(team.teamId,task)
                                }else if( task.sharedTaskStatus == SharedTaskStatus.REJECTED_CONFIRMATION && (System.currentTimeMillis() - task.lastTimeModified > 3600) ){
                                    teamViewModel.onMakeDoneRequestOfSharedTask(team.teamId,task)
                                }
                            },
                            onSelectTeam = { team -> teamViewModel.onSelectTeam(team.teamId) },
                            onApproveRequestClick ={ userId, team, task ->
                                teamViewModel.onApproveDoneRequestOfSharedTask(team.teamId, userId,task)
                            },
                            onRejectRequestClick ={ userId, team, task->
                                teamViewModel.onRejectDoneRequestOfSharedTask(team.teamId, userId, task, "Solicitud rechazada por el propietario del equipo")
                            }
                        )

                        1 -> PersonalTasks(
                            paddingValues = padding,
                            userState = userState,
                            onCreateTask = {
                                appNavController.navigate(NewPersonalTaskScreen){
                                    popUpTo(HomeScreen){
                                        inclusive = false
                                    }
                                }
                            },
                            onPersonalTaskChecked = { userViewModel.onPersonalTaskChecked(it.taskId) }
                        )

                        2 -> Teams(
                            paddingValues = padding,
                            userState = userState,
                            onTeamClick = { userId, team ->
                                appNavController.navigate(TeamTasksScreen(team.teamId,userId)){
                                    launchSingleTop = true
                                }
                            },
                            onNewTeamClick = {userId ->
                                appNavController.navigate(NewTeamScreen(userId)){
                                    popUpTo(HomeScreen)
                                }
                            }
                        )

                        3 -> {
                            val currentUserState = userState
                            val currentUsername = when(currentUserState) {
                                is com.mypackage.uei_app.ui.viewmodels.UserUIState.HasTeams -> currentUserState.user.profile.username
                                is com.mypackage.uei_app.ui.viewmodels.UserUIState.NoTeams -> currentUserState.user.profile.username
                                else -> "Usuario"
                            }

                            Profile(
                                userId = userId,
                                username = currentUsername,
                                paddingValues = padding
                            )
                        }
                    }
                }
            }

            composable<PersonalTasksScreen>{
                // Esta ruta ya no se usa porque PersonalTasks está en el pager
                // Pero la mantenemos por compatibilidad
            }

            composable<NewPersonalTaskScreen> {
                NewPersonalTask(
                    paddingValues = padding,
                    onSubmit = { metadata ->
                        userViewModel.onCreateNewPersonalTask(metadata)
                        appNavController.navigate(HomeScreen) {
                            popUpTo(HomeScreen) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                        scope.launch {
                            pagerState.scrollToPage(1) // Volver a PersonalTasks
                        }
                    }
                )
            }

            composable<NewSharedTaskScreen> { backStackEntry ->
                val routeClass = backStackEntry.toRoute<NewSharedTaskScreen>()
                //Here we can ensure we are listening to the correct team
                teamViewModel.onSelectTeam(routeClass.teamId)
                NewSharedTask(
                    userId = routeClass.issuerId,
                    teamState = teamState,
                    paddingValues = padding,
                    onSubmit = { metadata ->
                        teamViewModel.onCreateNewSharedTask(routeClass.teamId,metadata)
                        appNavController.popBackStack()
                    }
                )
            }

            composable<TeamScreen> {
                // Esta ruta ya no se usa porque Teams está en el pager
                // Pero la mantenemos por compatibilidad
            }

            composable<TeamTasksScreen>{ backstackEntry ->
                val graphClass = backstackEntry.toRoute<TeamTasksScreen>()
                teamViewModel.onSelectTeam(graphClass.teamId)
                TeamTasks(
                    paddingValues = padding,
                    teamState = teamState,
                    currentUserId = graphClass.userId,
                    onCreateNewTask = { teamId: String, userId: String ->
                        appNavController.navigate(NewSharedTaskScreen(teamId,userId)){
                            launchSingleTop = true
                        }
                    },
                    onItemCheck = { userId: String, team: Team, task: SharedTask ->
                        if(userId != team.info.owner){
                            teamViewModel.onMakeDoneRequestOfSharedTask(team.info.teamId,task)
                        }
                    },
                    onApproveRequestClick = { userId: String, team: Team, task: SharedTask ->
                        teamViewModel.onApproveDoneRequestOfSharedTask(team.info.teamId,userId,task)
                    },
                    onRejectRequestClick = { userId: String, team: Team, task: SharedTask ->
                        teamViewModel.onRejectDoneRequestOfSharedTask(team.info.teamId, userId, task, "Solicitud rechazada por el propietario del equipo")
                    },
                    onDeleteTeam = { teamId: String ->
                        appNavController.navigate(DeleteTeamScreen(teamId)) {
                            launchSingleTop = true
                        }
                    },
                    onRemoveUser = { teamId: String ->
                        appNavController.navigate(RemoveUserFromTeamScreen(teamId)) {
                            launchSingleTop = true
                        }
                    },
                    onAddUser = { teamId: String ->
                        appNavController.navigate(AddUserToTeamScreen(teamId)) {
                            launchSingleTop = true
                        }
                    },
                    onNavigateToStats = {
                        appNavController.navigate(DashTaskUserScreen){
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable<DashTaskUserScreen> {
                DashTaskUser(
                    paddingValues = padding,
                    userState = userState,
                    teamState = teamState,
                    currentUserId = userId
                )
            }

            composable<NewTeamScreen> { backStackEntry ->
                val routeClass = backStackEntry.toRoute<NewTeamScreen>()
                NewTeam(
                    issuer = routeClass.userId,
                    paddingValues = padding,
                    userIndex = userIndex,
                    onCreateTeam = { issuer, members, teamName ->
                        userIndex.find { user -> user.userId == issuer }?.let {
                            println("creating new team")
                            teamViewModel.onCreateTeam(
                                it,
                                members,
                                teamName
                            )
                        }


                        appNavController.popBackStack()
                    }
                )
            }

            composable<ProfileScreen> {
                // Esta ruta ya no se usa porque Profile está en el pager
                // Pero la mantenemos por compatibilidad
            }

            composable<InvitationsScreen> {
                Invitations(

                    paddingValues = padding,
                    invitationList = userInvitations,
                    onAcceptInvitation = { invitation ->
                        userViewModel.onAcceptInvitation(invitation)
                    },
                    onDeclineInvitation = { invitation ->
                        userViewModel.onDeclineInvitation(invitation)
                    }
                )
            }

            composable<DeleteTeamScreen> { backStackEntry ->
                val routeClass = backStackEntry.toRoute<DeleteTeamScreen>()
                teamViewModel.onSelectTeam(routeClass.teamId)

                // Extract team from current teamState
                val team = when (val currentTeamState = teamState) {
                    is com.mypackage.uei_app.ui.viewmodels.TeamUIState.TeamWithTasks -> currentTeamState.team
                    is com.mypackage.uei_app.ui.viewmodels.TeamUIState.TeamWithNoTasks -> currentTeamState.team
                    else -> null
                }

                team?.let {
                    DeleteTeam(
                        paddingValues = padding,
                        team = it,
                        onConfirmDelete = { teamToDelete ->
                            teamViewModel.deleteTeam(teamToDelete)
                            appNavController.navigate(HomeScreen){
                                popUpTo(HomeScreen){
                                    inclusive = true
                                }
                                launchSingleTop = true
                            }
                        },
                        onCancel = {
                            appNavController.popBackStack()
                        }
                    )
                }
            }

            composable<AddUserToTeamScreen> { backStackEntry ->
                val routeClass = backStackEntry.toRoute<AddUserToTeamScreen>()
                teamViewModel.onSelectTeam(routeClass.teamId)
                AddUserToTeam(
                    paddingValues = padding,
                    teamState = teamState,
                    userIndex = userIndex,
                    onAddUser = { team, owner, toAdd ->
                        teamViewModel.onSendInvitation(owner,toAdd,team.info)
                        appNavController.popBackStack()
                    },
                    onCancel = {
                        appNavController.popBackStack()
                    }
                )
            }

            composable<RemoveUserFromTeamScreen> { backStackEntry ->
                val routeClass = backStackEntry.toRoute<RemoveUserFromTeamScreen>()
                teamViewModel.onSelectTeam(routeClass.teamId)
                RemoveUserFromTeam(
                    paddingValues = padding,
                    teamState = teamState,
                    onRemoveUser = { team, userId ->
                        teamViewModel.onRemoveUser(team,userId)
                        appNavController.popBackStack()
                    },
                    onCancel = {
                        appNavController.popBackStack()
                    }
                )
            }
        }
    }

    LaunchedEffect(Unit) {
        while(true){
            val currentTime = System.currentTimeMillis()
            userViewModel.checkForExpiredTasks(currentTime)
            teamViewModel.checkForExpiredTasks(currentTime)
            delay(60_000L)
        }
    }

}
