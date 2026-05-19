package com.elderlyphone.app.util

import android.Manifest
import androidx.fragment.app.FragmentActivity
import com.permissionx.guolindev.PermissionX

object PermissionsHelper {

    val CALL_PERMISSIONS = listOf(Manifest.permission.CALL_PHONE)
    val SETUP_PERMISSIONS = listOf(
        Manifest.permission.CAMERA,
        Manifest.permission.READ_CONTACTS,
        Manifest.permission.RECORD_AUDIO
    )

    fun requestCallPermission(activity: FragmentActivity, onGranted: () -> Unit) {
        PermissionX.init(activity)
            .permissions(CALL_PERMISSIONS)
            .request { allGranted, _, _ ->
                if (allGranted) onGranted()
            }
    }

    fun requestSetupPermissions(activity: FragmentActivity, onGranted: () -> Unit) {
        PermissionX.init(activity)
            .permissions(SETUP_PERMISSIONS)
            .request { allGranted, _, _ ->
                if (allGranted) onGranted()
            }
    }

    fun requestAudioPermission(activity: FragmentActivity, onGranted: () -> Unit) {
        PermissionX.init(activity)
            .permissions(Manifest.permission.RECORD_AUDIO)
            .request { allGranted, _, _ ->
                if (allGranted) onGranted()
            }
    }
}
