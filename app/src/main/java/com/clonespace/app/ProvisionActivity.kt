package com.clonespace.app

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.Intent
import android.os.Bundle

class ProvisionActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (intent.action == "android.app.action.GET_PROVISIONING_MODE") {
            val result = Intent()
            result.putExtra("android.app.extra.PROVISIONING_MODE", 2) // managed profile
            setResult(RESULT_OK, result)
        } else {
            setResult(RESULT_OK)
        }
        finish()
    }
}
