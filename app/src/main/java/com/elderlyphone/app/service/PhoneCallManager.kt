package com.elderlyphone.app.service

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.net.Uri
import androidx.core.content.ContextCompat

class PhoneCallManager(private val context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("emergency", Context.MODE_PRIVATE)

    fun call(phoneNumber: String) {
        val intent = if (hasCallPermission()) {
            Intent(Intent.ACTION_CALL).apply {
                data = Uri.parse("tel:$phoneNumber")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
        } else {
            Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:$phoneNumber")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
        }
        context.startActivity(intent)
    }

    fun emergencyCall() {
        val number = prefs.getString("number", "110") ?: "110"
        call(number)
    }

    fun setEmergencyNumber(number: String) {
        prefs.edit().putString("number", number).apply()
    }

    fun getEmergencyNumber(): String = prefs.getString("number", "110") ?: "110"

    fun hasCallPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) ==
            PackageManager.PERMISSION_GRANTED
}
