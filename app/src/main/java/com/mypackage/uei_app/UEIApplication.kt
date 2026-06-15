package com.mypackage.uei_app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import androidx.datastore.preferences.preferencesDataStore
import com.mypackage.uei_app.data.EmailStorage
import com.mypackage.uei_app.data.datasource.FirebaseAuthDataSource
import com.mypackage.uei_app.data.datasource.FirebaseEventDataSource
import com.mypackage.uei_app.data.datasource.FirebaseInvitationDataSource
import com.mypackage.uei_app.data.datasource.FirebasePersonalTaskDataSource
import com.mypackage.uei_app.data.datasource.FirebaseSharedTaskDataSource
import com.mypackage.uei_app.data.datasource.FirebaseTeamDataSource
import com.mypackage.uei_app.data.datasource.FirebaseUserDataSource
import com.mypackage.uei_app.data.repositories.EventRepository
import com.mypackage.uei_app.data.repositories.InvitationRepository
import com.mypackage.uei_app.data.repositories.TaskRepository
import com.mypackage.uei_app.data.repositories.TeamRepository
import com.mypackage.uei_app.data.repositories.UserRepository
import com.mypackage.uei_app.data.service.SessionService
import com.mypackage.uei_app.notifications.NotificationService

/*
* Esta clase solo está por propósitos de DI
* */

class UEIApplication : Application() {
    private val dataStore by preferencesDataStore(name = "session_prefs")

    override fun onCreate() {
        super.onCreate()
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(
                NotificationService.SERVICE_CHANNEL_ID,
                "Background service",
                NotificationManager.IMPORTANCE_LOW
            )
        )
        nm.createNotificationChannel(
            NotificationChannel(
                NotificationService.MESSAGE_CHANNEL_ID,
                "Event notifications",
                NotificationManager.IMPORTANCE_DEFAULT
            )
        )
    }

    /*DataSources */
    private val firebaseAuthDS by lazy { FirebaseAuthDataSource() }
    private val firebasePTaskDS by lazy { FirebasePersonalTaskDataSource() }
    private val firebaseSTaskDS by lazy { FirebaseSharedTaskDataSource() }
    private val firebaseTeamDS by lazy { FirebaseTeamDataSource() }
    private val firebaseUserDS by lazy { FirebaseUserDataSource() }
    private val firebaseInvDS by lazy{ FirebaseInvitationDataSource() }
    val firebaseEventDS by lazy{ FirebaseEventDataSource() }

    private val emailStorage by lazy { EmailStorage(dataStore) }
    /*Rpositorios*/
    val taskRepository by lazy { TaskRepository(firebasePTaskDS, firebaseSTaskDS) }
    val teamRepository by lazy { TeamRepository(firebaseTeamDS, firebaseUserDS, firebaseSTaskDS) }
    val userRepository by lazy { UserRepository(firebaseUserDS, firebasePTaskDS) }
    val invitationRepository by lazy{ InvitationRepository(firebaseInvDS, firebaseTeamDS, firebaseUserDS) }

    val eventRepository by lazy{ EventRepository(firebaseEventDS) }
    /*Services*/
    val sessionService by lazy { SessionService(firebaseAuthDS, userRepository, emailStorage) }

}