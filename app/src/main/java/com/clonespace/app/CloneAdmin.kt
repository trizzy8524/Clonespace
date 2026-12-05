package com.clonespace.app

import android.app.admin.DeviceAdminReceiver
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter

class CloneAdmin : DeviceAdminReceiver() {
    companion object {
        fun link(context: Context) {
            val dpm = context.getSystemService(DevicePolicyManager::class.java)
            val me = ComponentName(context, CloneAdmin::class.java)
            val filter = IntentFilter(CloneActivity.ACTION)
            filter.addCategory(Intent.CATEGORY_DEFAULT)
            dpm.addCrossProfileIntentFilter(
                me, filter,
                DevicePolicyManager.FLAG_PARENT_CAN_ACCESS_MANAGED or DevicePolicyManager.FLAG_MANAGED_CAN_ACCESS_PARENT
            )
        }
    }

    override fun onProfileProvisioningComplete(context: Context, intent: Intent) {
        val dpm = context.getSystemService(DevicePolicyManager::class.java)
        val me = ComponentName(context, CloneAdmin::class.java)
        dpm.setProfileName(me, "Clone Space")
        try {
            link(context)
        } catch (e: Exception) {
        }
        dpm.setProfileEnabled(me)
    }
}
