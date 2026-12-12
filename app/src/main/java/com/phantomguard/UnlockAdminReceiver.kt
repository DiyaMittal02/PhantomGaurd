package com.phantomguard

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import android.os.UserHandle

class UnlockAdminReceiver : DeviceAdminReceiver() {
    override fun onPasswordFailed(context: Context, intent: Intent, user: UserHandle) {
        IncidentStore.add(context, "Failed unlock attempt", "Android reported an incorrect device credential.")
    }

    override fun onPasswordSucceeded(context: Context, intent: Intent, user: UserHandle) {
        IncidentStore.add(context, "Unlock after failed attempt", "The device was unlocked after one or more failed attempts.")
    }
}
