package com.clonespace.app

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.os.Bundle
import android.widget.Toast

/** Runs inside the work profile. Installs a shared copy of an app there. */
class CloneActivity : Activity() {
    companion object {
        const val ACTION = "com.clonespace.app.CLONE"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pkg = intent.getStringExtra("pkg")
        val dpm = getSystemService(DevicePolicyManager::class.java)
        val me = ComponentName(this, CloneAdmin::class.java)
        val ok = try {
            pkg != null && dpm.isProfileOwnerApp(packageName) && dpm.installExistingPackage(me, pkg)
        } catch (e: Exception) {
            false
        }
        Toast.makeText(this, if (ok) "Clone added" else "Could not clone this app", Toast.LENGTH_SHORT).show()
        finish()
    }
}
