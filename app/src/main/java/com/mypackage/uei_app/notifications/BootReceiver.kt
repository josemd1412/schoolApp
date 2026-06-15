package com.mypackage.uei_app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.google.firebase.auth.FirebaseAuth

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(p0: Context, p1: Intent) {
        println("BootReceiver: Starting")
        if (p1.action == Intent.ACTION_BOOT_COMPLETED) {
            val currentUser = FirebaseAuth.getInstance().currentUser
            println("BootReceiver: User: ${currentUser}")
            if (currentUser != null) {
                NotificationService.startNotificationService(p0, currentUser.uid)
            }
        }
    }

}