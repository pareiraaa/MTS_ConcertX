package com.concertx.app.utils

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREF_NAME = "concertx_session"
        private const val KEY_USER_ID = "user_id"
        private const val NO_USER = -1
    }

    fun saveUserId(userId: Int) {
        prefs.edit().putInt(KEY_USER_ID, userId).apply()
    }

    fun getUserId(): Int {
        return prefs.getInt(KEY_USER_ID, NO_USER)
    }

    fun isLoggedIn(): Boolean {
        return getUserId() != NO_USER
    }

    fun logout() {
        prefs.edit().remove(KEY_USER_ID).apply()
    }
}