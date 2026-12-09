package com.skillpulse.app.notifications

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class SkillPulseFirebaseMessagingService : FirebaseMessagingService() {

    @Suppress("OVERRIDE_DEPRECATION", "DEPRECATION")
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "FCM registration token refreshed")
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val title = message.notification?.title
            ?: message.data["title"]
            ?: "SkillPulse Update"
        val body = message.notification?.body
            ?: message.data["body"]
            ?: "Open SkillPulse to continue your learning plan."
        val sessionId = message.data["sessionId"] ?: message.messageId ?: "fcm_general"

        StudyReminderNotificationHelper.showReminder(
            context = applicationContext,
            sessionId = sessionId,
            title = title,
            body = body
        )
    }

    private companion object {
        const val TAG = "SkillPulseFCM"
    }
}
