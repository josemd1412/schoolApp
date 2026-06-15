package com.mypackage.uei_app.data.datasource

import com.google.firebase.auth.ActionCodeSettings
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class FirebaseAuthDataSource(
    private val authRef : FirebaseAuth = FirebaseAuth.getInstance()
) {

    fun observeCurrentUser() : Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener{ firebaseAuth ->
            trySend(firebaseAuth.currentUser)
        }
        authRef.addAuthStateListener(listener)
        awaitClose { authRef.removeAuthStateListener(listener) }
    }

    suspend fun sendLink(email : String) : Unit =
        suspendCancellableCoroutine { continuation ->
            val actionCodeSettings = ActionCodeSettings.newBuilder()
                .setUrl("https://uei-dbapp.firebaseapp.com")
                .setHandleCodeInApp(true)
                .setAndroidPackageName(
                    "com.mypackage.uei_app",
                    true,
                    null
                )
                .build()

            authRef.sendSignInLinkToEmail(email,actionCodeSettings)
                .addOnSuccessListener { continuation.resume(Unit)  }
                .addOnFailureListener { continuation.resumeWithException(it) }

            continuation.invokeOnCancellation {  }
        }

    suspend fun signIn(email : String, validationLink: String) : Unit =
        suspendCancellableCoroutine { continuation ->
            authRef.signInWithEmailLink(email, validationLink )
                .addOnSuccessListener { continuation.resume(Unit) }
                .addOnFailureListener { continuation.resumeWithException(it) }
            continuation.invokeOnCancellation {  }
        }
    suspend fun signInWithGoogle(idToken: String): FirebaseUser?{
        val credential = GoogleAuthProvider.getCredential(idToken, null);
        val authResult =  authRef.signInWithCredential(credential).await()
        return authResult.user
    }
    fun signOut() : Unit {
        authRef.signOut()
    }



}

