package com.cakecom.utils
import com.cakecom.R
import android.content.Context
import android.content.SharedPreferences
import android.util.Log



//--------------------------------Define Preference:: Akarshan--------------------------------//

class SharedPreference(context: Context) {
    val preference: SharedPreferences =
        context.getSharedPreferences(context.getString(R.string.app_name), Context.MODE_PRIVATE)
    val editor: SharedPreferences.Editor = preference.edit()

    companion object {
        var instance: SharedPreference? = null
        fun get(ctx: Context): SharedPreference {
            if (instance == null) {
                instance = SharedPreference(ctx)
            }
            return instance!!
        }
    }

    var deviceToken: String?
        get() = preference["deviceToken", "1"]!!
        set(value) = preference.set("deviceToken", value)

    operator fun SharedPreferences.set(key: String, value: Any?) {
        when (value) {
            is Int -> edit { it.putInt(key, value) }
            is String? -> edit { it.putString(key, value) }
            is Boolean -> edit { it.putBoolean(key, value) }
            is Float -> edit { it.putFloat(key, value) }
            is Long -> edit { it.putLong(key, value) }
            else -> Log.e("TAG", "Setting shared pref failed for key: $key and value: $value ")
        }
    }

    private inline fun SharedPreferences.edit(operation: (SharedPreferences.Editor) -> Unit) {
        val editor = this.edit()
        operation(editor)
        editor.apply()
    }

    inline operator fun <reified T : Any> SharedPreferences.get(
        key: String,
        defaultValue: T? = null
    ): T? {
        return when (T::class) {
            String::class -> getString(key, defaultValue as? String) as T?
            Int::class -> getInt(key, defaultValue as? Int ?: -1) as T?
            Boolean::class -> getBoolean(key, defaultValue as? Boolean ?: false) as T?
            Float::class -> getFloat(key, defaultValue as? Float ?: -1f) as T?
            Long::class -> getLong(key, defaultValue as? Long ?: -1) as T?
            else -> throw UnsupportedOperationException("Not yet implemented")
        }
    }
    //--------------------------------Define Your Global Variable Here:: DeveloperDaya--------------------------------//

    var laguageSelected: String
        get() = preference["laguageSelected", ""]!!
        set(value) = preference.set("laguageSelected", value)

    var introScreen: String
        get() = preference["introScreen", ""]!!
        set(value) = preference.set("introScreen", value)

    var loginIN: String
        get() = preference["loginIN", ""]!!
        set(value) = preference.set("loginIN", value)

    var profileComplete: String
        get() = preference["profileComplete", ""]!!
        set(value) = preference.set("profileComplete", value)

    var notification: Boolean
        get() = preference["notification", false] ?: false
        set(value) = preference.set("notification", value)

    var accessToken: String
        get() = preference["accessToken", ""]!!
        set(value) = preference.set("accessToken", value)

    var loggedIn: String
        get() = preference["loggedIn", ""]!!
        set(value) = preference.set("loggedIn", value)

    var firstName: String
        get() = preference["firstName", ""]!!
        set(value) = preference.set("firstName", value)

    var lastName: String
        get() = preference["lastName", ""]!!
        set(value) = preference.set("lastName", value)

    var countryCode: String
        get() = preference["countryCode", ""]!!
        set(value) = preference.set("countryCode", value)

    var email: String
        get() = preference["email", ""]!!
        set(value) = preference.set("email", value)

    var phoneNo: String
        get() = preference["phoneNo", ""]!!
        set(value) = preference.set("phoneNo", value)

    var profileImage: String
        get() = preference["profileImage", ""]!!
        set(value) = preference.set("profileImage", value)

    fun removePreferences() {
        editor.clear().apply()
    }



}
