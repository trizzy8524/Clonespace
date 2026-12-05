package com.clonespace.app

import android.app.admin.DeviceAdminReceiver
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter

class CloneAdmin : DeviceAdminReceiver() {
    override fun onProfileProvisioningComplete(context: Context, intent: Intent) {
        val dpm = context.getSystemService(DevicePolicyManager::class.java)
        val me = ComponentName(context, CloneAdmin::class.java)
        dpm.setProfileName(me, "Clone Space")
        // Let the personal side send "clone this app" requests into the profile.
        val filter = IntentFilter(CloneActivity.ACTION)
        filter.addCategory(Intent.CATEGORY_DEFAULT)
        dpm.addCrossProfileIntentFilter(me, filter, DevicePolicyManager.FLAG_PARENT_CAN_ACCESS_MANAGED)
        dpm.setProfileEnabled(me)
    }
}
