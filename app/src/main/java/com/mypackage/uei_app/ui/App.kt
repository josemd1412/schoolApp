package com.mypackage.uei_app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.mypackage.uei_app.ui.screens.AppGraph
import com.mypackage.uei_app.ui.screens.AuthGraph
import com.mypackage.uei_app.ui.screens.MainApp
import com.mypackage.uei_app.ui.screens.MainAppScreen
import com.mypackage.uei_app.ui.screens.SplashGraph
import com.mypackage.uei_app.ui.screens.app.Splash
import com.mypackage.uei_app.ui.screens.app.SplashScreen
import com.mypackage.uei_app.ui.screens.auth.ConfirmEmail
import com.mypackage.uei_app.ui.screens.auth.ConfirmEmailScreen
import com.mypackage.uei_app.ui.screens.auth.MainLogin
import com.mypackage.uei_app.ui.screens.auth.MainLoginScreen
import com.mypackage.uei_app.ui.screens.auth.NewUser
import com.mypackage.uei_app.ui.screens.auth.NewUserScreen
import com.mypackage.uei_app.ui.viewmodels.SessionStatus
import com.mypackage.uei_app.ui.viewmodels.SessionViewModel


@Composable
fun UEIApp(
    sessionViewModel: SessionViewModel,
    onGoogleSignInRequest: () -> Unit = {},
    isDarkTheme: Boolean = false,
    onThemeToggle: () -> Unit = {}
){

    val navController = rememberNavController();

    val sessionState by sessionViewModel.sessionState.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = SplashGraph
    ){
        navigation<AuthGraph>( startDestination = MainLoginScreen){

            composable<MainLoginScreen> {
                MainLogin(
                    onLogin = { email ->
                        if(sessionState == SessionStatus.DifferentDevice){
                            sessionViewModel.onSignIn(email)
                        }else{
                            sessionViewModel.onSendEmail(email)
                            navController.navigate(ConfirmEmailScreen(email)){
                                popUpTo(MainLoginScreen)
                                launchSingleTop = true
                            }
                        }
                    },
                    onGoogleSignIn = onGoogleSignInRequest
                )
            }

            composable<ConfirmEmailScreen>{
                val routeClass = it.toRoute<ConfirmEmailScreen>()
                ConfirmEmail(
                    email = routeClass.email,
                    onRetry = { email ->
                        sessionViewModel.onSendEmail(email)
                    }
                )
            }

            composable<NewUserScreen>{ backStackEntry ->
                val routeClass = backStackEntry.toRoute<NewUserScreen>()
                NewUser(
                    onSubmit = { username  ->
                        sessionViewModel.onCreateNewProfile(routeClass.userId,username)
                        false   //TODO(Remover)
                    }
                )
            }

        }

        navigation<AppGraph>( startDestination = MainAppScreen){
            composable<MainAppScreen>{ backStackEntry ->
                val graphRouteClass = (remember(backStackEntry) {
                    navController.getBackStackEntry<AppGraph>()
                }).toRoute<AppGraph>()
                MainApp(
                    rootNavController = navController,
                    sessionViewModel = sessionViewModel,
                    userId = graphRouteClass.userId,
                    isDarkTheme = isDarkTheme,
                    onThemeToggle = onThemeToggle
                )
            }
        }

        navigation<SplashGraph>( startDestination = SplashScreen){
            composable<SplashScreen>{
                Splash()
            }
        }
    }

    LaunchedEffect(sessionState) {
        when(sessionState){
            SessionStatus.Waiting -> {
                navController.navigate(SplashGraph){
                    popUpTo(0){
                        inclusive = true
                    }
                }
            }
            is SessionStatus.Authenticated -> {

                navController.navigate(AppGraph((sessionState as SessionStatus.Authenticated).userUid)){
                    popUpTo(0){
                        inclusive = true
                    }
                }
            }
            SessionStatus.Unauthenticated -> {

                navController.navigate(AuthGraph){
                    popUpTo(0){
                        inclusive = true
                    }
                }
            }

            is SessionStatus.NoProfileFound -> {
                navController.navigate(NewUserScreen((sessionState as SessionStatus.NoProfileFound).userUid)){
                    popUpTo(0){
                        inclusive = true
                    }
                }
            }

            SessionStatus.DifferentDevice -> {
                navController.navigate(AuthGraph){
                    popUpTo(0){
                        inclusive = true
                    }
                }
            }

        }
    }
}

