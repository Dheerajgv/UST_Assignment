package com.dheeraj.ustassignment.data

import android.content.Context
import androidx.core.content.edit


class AuthPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    var accessToken: String?
        get() = prefs.getString("access_token", null)
        set(value) = prefs.edit { putString("access_token", value) }

    fun clear() {
        prefs.edit { clear() }
    }
}