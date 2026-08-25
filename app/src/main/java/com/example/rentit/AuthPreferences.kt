package com.example.rentit

import android.content.Context
import android.content.SharedPreferences

class AuthPreferences(context: Context) {

    private val preferences: SharedPreferences =
        context.getSharedPreferences(
            "rentit_auth",
            Context.MODE_PRIVATE
        )

    companion object {
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_EMAIL = "user_email"
    }

    fun isLoggedIn(): Boolean {
        return preferences.getBoolean(KEY_IS_LOGGED_IN, false)
    }

    fun saveUser(
        name: String,
        email: String
    ) {
        preferences.edit()
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .putString(KEY_USER_NAME, name)
            .putString(KEY_USER_EMAIL, email)
            .apply()
    }

    fun getUserName(): String {
        return preferences.getString(KEY_USER_NAME, "") ?: ""
    }

    fun getUserEmail(): String {
        return preferences.getString(KEY_USER_EMAIL, "") ?: ""
    }

    fun logout() {
        preferences.edit()
            .clear()
            .apply()
    }
}