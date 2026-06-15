package com.mypackage.uei_app

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.mypackage.uei_app.notifications.NotificationService
import com.mypackage.uei_app.ui.UEIApp
import com.mypackage.uei_app.ui.theme.UEIAppTheme
import com.mypackage.uei_app.ui.theme.rememberThemeState
import com.mypackage.uei_app.ui.viewmodels.SessionStatus
import com.mypackage.uei_app.ui.viewmodels.SessionViewModel
import com.mypackage.uei_app.ui.viewmodels.SessionViewModelFactory
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val sessionViewModel: SessionViewModel by viewModels(
        factoryProducer = { SessionViewModelFactory(application as UEIApplication) }
    )

    private lateinit var googleSignInClient: GoogleSignInClient
    private lateinit var googleSignInLauncher: ActivityResultLauncher<Intent>

    private val notifPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* result ignored — service checks the grant before posting */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestNotificationPermissionIfNeeded()

        observeSessionForService()

        // Configurar Google Sign In
        setupGoogleSignIn()

        enableEdgeToEdge()
        setContent {
            // Gestión de tema con persistencia
            val (isDarkTheme, toggleTheme) = rememberThemeState()

            UEIAppTheme(darkTheme = isDarkTheme) {
                UEIApp(
                    sessionViewModel = sessionViewModel,
                    onGoogleSignInRequest = { launchGoogleSignIn() },
                    isDarkTheme = isDarkTheme,
                    onThemeToggle = toggleTheme
                )
            }
        }

        // Handle intent if present
        if (intent != null) {
            handleLinkIfPresent(intent)
        }
    }

    private fun observeSessionForService() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                sessionViewModel.sessionState.collect { state ->
                    when (state) {
                        is SessionStatus.Authenticated ->
                            NotificationService.startNotificationService(
                                applicationContext,
                                state.userUid
                            )
                        SessionStatus.Unauthenticated, SessionStatus.DifferentDevice ->
                            NotificationService.stopNotificationService(applicationContext)
                        else -> Unit
                    }
                }
            }
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            == PackageManager.PERMISSION_GRANTED
        ) return
        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    private fun setupGoogleSignIn() {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .build()

        googleSignInClient = GoogleSignIn.getClient(this, gso)

        googleSignInLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (isFinishing || isDestroyed) return@registerForActivityResult
            if (result.resultCode == Activity.RESULT_OK) {
                val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
                handleSignInResult(task)
            }
        }
    }

    private fun launchGoogleSignIn() {
        if (isFinishing || isDestroyed) return
        try {
            val signInIntent = googleSignInClient.signInIntent
            googleSignInLauncher.launch(signInIntent)
        } catch (e: Exception) {
            println("Error launching Google Sign In: ${e.message}")
        }
    }

    private fun handleSignInResult(completedTask: Task<GoogleSignInAccount>) {
        if (isFinishing || isDestroyed) return
        try {
            val account = completedTask.getResult(ApiException::class.java)
            val idToken = account?.idToken

            if (idToken != null) {
                sessionViewModel.onSignInWithGoogle(idToken)
            }
        } catch (e: ApiException) {
            println("Google Sign In failed: ${e.message}")
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (isFinishing || isDestroyed) return
        setIntent(intent)
        handleLinkIfPresent(intent)
    }

    private fun handleLinkIfPresent(intent: Intent?) {
        val link = intent?.data?.toString() ?: return

        val auth = FirebaseAuth.getInstance()
        if (!auth.isSignInWithEmailLink(link)) {
            return
        }

        lifecycleScope.launch {
            if (isFinishing || isDestroyed) return@launch
            
            sessionViewModel.onSaveLink(link)
            if (sessionViewModel.sessionState.value != SessionStatus.DifferentDevice) {
                sessionViewModel.onSignIn()
            }
        }
    }
}
