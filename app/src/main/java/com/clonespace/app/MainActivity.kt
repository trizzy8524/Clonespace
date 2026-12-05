package com.clonespace.app

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Intent
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.os.Process
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var root: LinearLayout
    private val dpm by lazy { getSystemService(DevicePolicyManager::class.java) }
    private val la by lazy { getSystemService(LauncherApps::class.java) }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_LONG).show()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(dp(16), dp(24), dp(16), dp(24))
        val sv = ScrollView(this)
        sv.addView(root)
        setContentView(sv)
        // Only the copy inside the work profile should answer clone requests.
        val inProfile = dpm.isProfileOwnerApp(packageName)
        packageManager.setComponentEnabledSetting(
            ComponentName(this, CloneActivity::class.java),
            if (inProfile) PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            PackageManager.DONT_KILL_APP
        )
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        render()
    }

    private fun label(s: String, size: Float, bold: Boolean = false) {
        val t = TextView(this)
        t.text = s
        t.textSize = size
        if (bold) t.setTypeface(t.typeface, android.graphics.Typeface.BOLD)
        t.setPadding(0, dp(8), 0, dp(8))
        root.addView(t)
    }

    private fun row(text: CharSequence, icon: Drawable, onClick: () -> Unit) {
        icon.setBounds(0, 0, dp(40), dp(40))
        val t = TextView(this)
        t.text = text
        t.textSize = 16f
        t.gravity = Gravity.CENTER_VERTICAL
        t.setPadding(0, dp(10), 0, dp(10))
        t.compoundDrawablePadding = dp(14)
        t.setCompoundDrawablesRelative(icon, null, null, null)
        t.setOnClickListener { onClick() }
        root.addView(t)
    }

    private fun render() {
        root.removeAllViews()
        label("Clone Space", 26f, true)
        if (dpm.isProfileOwnerApp(packageName)) {
            label("This is the work-profile copy of Clone Space. Open Clone Space from your normal app list to add clones.", 16f)
      try { CloneAdmin.link(this); label("Link to your main apps: ready", 16f) } catch (e: Exception) { label("Link failed: " + e, 16f) }      
            return
        }
        val work = la.profiles.firstOrNull { it != Process.myUserHandle() }
        if (work == null) {
            label("Clone Space keeps a second copy of your apps in a separate Android work profile.", 16f)
            val b = Button(this)
            b.text = "Set up Clone Space"
            b.setOnClickListener { setup() }
            root.addView(b)
            return
        }
        val clones = try {
            la.getActivityList(null, work).filter { it.applicationInfo.packageName != packageName }
        } catch (e: Exception) {
            emptyList()
        }
        label("Your clones", 20f, true)
        if (clones.isEmpty()) label("None yet. Pick an app below.", 14f)
        for (c in clones) {
            row(c.label, c.getIcon(0)) {
                try {
                    la.startMainActivity(c.componentName, work, null, null)
                } catch (e: Exception) {
                    toast("Open it from the Work tab of your app drawer")
                }
            }
        }
        label("Add a clone", 20f, true)
        val cloned = clones.map { it.applicationInfo.packageName }.toSet()
        val main = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = packageManager.queryIntentActivities(main, 0)
            .filter { it.activityInfo.packageName != packageName && it.activityInfo.packageName !in cloned }
            .distinctBy { it.activityInfo.packageName }
            .sortedBy { it.loadLabel(packageManager).toString().lowercase() }
        for (a in apps) {
            val pkg = a.activityInfo.packageName
            row(a.loadLabel(packageManager), a.loadIcon(packageManager)) { add(pkg) }
        }
    }

    private fun add(pkg: String) {
        try {
            startActivity(Intent(CloneActivity.ACTION).putExtra("pkg", pkg))
        } catch (e: Exception) {
toast("Could not reach: " + e.toString())            
        }
    }

    private fun setup() {
        if (!dpm.isProvisioningAllowed(DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE)) {
            toast("This phone does not allow a work profile")
            return
        }
        val i = Intent(DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE)
        i.putExtra(
            DevicePolicyManager.EXTRA_PROVISIONING_DEVICE_ADMIN_COMPONENT_NAME,
            ComponentName(this, CloneAdmin::class.java)
        )
        try {
            startActivityForResult(i, 1)
        } catch (e: Exception) {
            toast("Could not start setup")
        }
    }
}                    
