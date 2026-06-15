package com.mypackage.uei_app.notifications

import android.Manifest
import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import androidx.core.app.TaskStackBuilder
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import com.mypackage.uei_app.MainActivity
import com.mypackage.uei_app.R
import com.mypackage.uei_app.UEIApplication
import com.mypackage.uei_app.data.datasource.FirebaseEventDataSource
import com.mypackage.uei_app.data.models.Event
import com.mypackage.uei_app.data.models.EventType
import com.mypackage.uei_app.data.models.dtos.EventDto
import com.mypackage.uei_app.data.models.dtos.toDomain
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

class NotificationService : LifecycleService() {

    companion object {
        const val SERVICE_CHANNEL_ID = "service_channel"
        const val MESSAGE_CHANNEL_ID = "message_channel"
        const val FOREGROUND_NOTIF_ID = 1

        fun startNotificationService(context: Context, userId: String) {
            val intent = Intent(context, NotificationService::class.java).apply {
                putExtra("USER_ID", userId)
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun stopNotificationService(context: Context) {
            context.stopService(Intent(context, NotificationService::class.java))
        }
    }

    private val currUser: MutableStateFlow<String?> = MutableStateFlow(null)
    private lateinit var eventDataSource: FirebaseEventDataSource
    private val inFlight = ConcurrentHashMap.newKeySet<String>()
    private val notifier by lazy { NotificationManagerCompat.from(this) }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val result = super.onStartCommand(intent, flags, startId)
        val userId = intent?.getStringExtra("USER_ID")
        currUser.value = userId
        println("NotificationService: User ${ currUser.value }")
        return result
    }

    override fun onCreate() {
        super.onCreate()
        eventDataSource = (application as UEIApplication).firebaseEventDS
        ServiceCompat.startForeground(
            this,
            FOREGROUND_NOTIF_ID,
            buildForegroundNotification(),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
        )
        lifecycleScope.launch {
            currUser.collectLatest { id ->
                if (id != null) {
                    println("NotificationService: User ${ id}")
                    collectEventsFor(id)
                }
            }
        }
    }

    private suspend fun collectEventsFor(userId: String) = coroutineScope {
        eventDataSource.observeEventsOfUser(userId)
            .buffer(Channel.UNLIMITED)
            .collect { events ->
                println("NotificationService: Received ${events.size} events for user $userId")
                events.forEach { event ->
                    println("NotificationService: Event ${event.id} - Type: ${event.extra.eventType}, Notified: ${event.extra.notified}")
                }
                events
                    .filter { !it.extra.notified && inFlight.add(it.id) }
                    .forEach { dto ->
                        println("NotificationService: Processing event ${dto.id}")
                        launch { processEvent(userId, dto) }
                    }
            }
    }

    private suspend fun processEvent(userId: String, dto: EventDto) {
        try {
            println("NotificationService: Processing event ${dto.id} for user $userId")
            postEventNotification(dto.toDomain())
            println("NotificationService: Posted notification for event ${dto.id}")
            eventDataSource.markEventNotified(userId, dto.id)
            println("NotificationService: Marked event ${dto.id} as notified")
            eventDataSource.deleteEvent(userId, dto.id)
            println("NotificationService: Deleted event ${dto.id}")
        } catch (e: Exception) {
            println("NotificationService: Error processing event ${dto.id}: ${e.message}")
        } finally {
            inFlight.remove(dto.id)
        }
    }

    private fun postEventNotification(event: Event) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            println("NotificationService: POST_NOTIFICATIONS permission not granted")
            return
        }
        println("NotificationService: Posting notification for event ${event.eventId} - Type: ${event.eventType}")
        notifier.notify(event.eventId.hashCode(), buildEventNotification(event))
    }

    private fun buildForegroundNotification(): Notification {
        return NotificationCompat.Builder(this, SERVICE_CHANNEL_ID)
            .setContentTitle("Don't know what to put here")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setOngoing(true)
            .setSilent(true)
            .build()
    }

    private fun buildDeepLink(event: Event): PendingIntent {
        val deepLinkUri = "ueiApp://mainPage/detail?notificationId=${event.eventId}"
        return TaskStackBuilder.create(this).run {
            addNextIntentWithParentStack(
                Intent(
                    Intent.ACTION_VIEW,
                    deepLinkUri.toUri(),
                    this@NotificationService,
                    MainActivity::class.java
                )
            )
            getPendingIntent(
                event.eventId.hashCode(),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )!!
        }
    }

    private fun buildEventNotification(event: Event): Notification {
        return NotificationCompat.Builder(this, MESSAGE_CHANNEL_ID)
            .setContentTitle(
                when (event.eventType) {
                    EventType.NEW_TASK_PUBLISHED -> "${event.objectName} publicó nueva tarea"
                    EventType.INCOMING_EXP_OF_PERSONAL_TASK -> "${event.objectName} esta a punto de vencerse..."
                    EventType.INCOMING_EXP_OF_SHARED_TASK -> "${event.objectName} esta a punto de vencerse..."
                    EventType.NEW_APPROVE_REQUEST_OF_SHARED_TASK -> "${event.objectName} ha sido marcado como completado. Revísalo!"
                }
            )
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentIntent(buildDeepLink(event))
            .setAutoCancel(true)
            .build()
    }
}
