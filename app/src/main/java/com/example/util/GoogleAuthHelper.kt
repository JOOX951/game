package com.example.util

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.OAuthProvider
import kotlinx.coroutines.tasks.await

object GoogleAuthHelper {
    const val WEB_CLIENT_ID = "1059260892785-r8afseosrjvu3hvdnoukhjcbqblkrnao.apps.googleusercontent.com"

    data class GoogleUserData(
        val googleId: String,
        val email: String,
        val displayName: String,
        val avatarUrl: String,
        val idToken: String
    )

    private fun Context.findActivity(): Activity? {
        var ctx = this
        while (ctx is ContextWrapper) {
            if (ctx is Activity) return ctx
            ctx = ctx.baseContext
        }
        return null
    }

    suspend fun signInWithGoogle(context: Context): Result<GoogleUserData> {
        return try {
            val activity = context.findActivity()
                ?: return Result.failure(Exception("Activity context is required for browser-based sign-in"))

            val firebaseAuth = FirebaseAuth.getInstance()

            val pendingTask = firebaseAuth.pendingAuthResult
            val authResult = if (pendingTask != null) {
                pendingTask.await()
            } else {
                val provider = OAuthProvider.newBuilder("google.com")
                provider.addCustomParameter("prompt", "select_account")
                firebaseAuth.startActivityForSignInWithProvider(activity, provider.build()).await()
            }

            val firebaseUser = authResult.user
                ?: return Result.failure(Exception("Firebase authentication succeeded, but user details are empty"))

            val email = firebaseUser.email ?: ""
            val displayName = firebaseUser.displayName.takeIf { !it.isNullOrBlank() }
                ?: email.substringBefore("@").ifBlank { "Gamer" }
            val avatarUrl = firebaseUser.photoUrl?.toString() ?: ""
            val googleId = firebaseUser.uid

            Result.success(
                GoogleUserData(
                    googleId = googleId,
                    email = email,
                    displayName = displayName,
                    avatarUrl = avatarUrl,
                    idToken = ""
                )
            )
        } catch (e: Exception) {
            Log.e("GoogleAuthHelper", "Firebase Google Sign-In failed: ${e.message}", e)
            Result.failure(e)
        }
    }
}
