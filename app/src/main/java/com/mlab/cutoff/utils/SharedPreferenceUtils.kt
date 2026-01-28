package com.mlab.cutoff.utils

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.mlab.cutoff.CutOffApplication


val pref by lazy { CutOffApplication.instance.preference }

object PrefKeys {
    const val APPS = "APPS"
}

@Suppress("unused")
class SharedPreferenceUtils(applicationContext: Context) {
    val preferences: SharedPreferences by lazy {
        applicationContext.getSharedPreferences(
            "${applicationContext.packageName}_preferences",
            Context.MODE_PRIVATE
        )
    }
    var editor: SharedPreferences.Editor = preferences.edit()

    inline fun <reified T : Any> read(key: String, defValue: T): T {
        return when (T::class) {
            String::class -> preferences.getString(key, defValue as String) as T
            Int::class -> preferences.getInt(key, defValue as Int) as T
            Long::class -> preferences.getLong(key, defValue as Long) as T
            Double::class-> preferences.getFloat(key, (defValue as Double).toFloat()).toDouble() as T
            Float::class-> preferences.getFloat(key, defValue as Float) as T
            Boolean::class -> preferences.getBoolean(key, defValue as Boolean) as T
            else -> preferences.getString(key, "{}").fromJson<T>()
        }
    }

    inline fun <reified T : Any> save(key: String, value: T) {
        when (T::class) {
            String::class -> editor.putString(key, value as String)
            Int::class -> editor.putInt(key, value as Int)
            Long::class -> editor.putLong(key, value as Long)
            Double::class -> editor.putFloat(key, (value as Double).toFloat() )
            Float::class-> editor.putFloat(key, value as Float)
            Boolean::class -> editor.putBoolean(key, value as Boolean)
            else -> editor.putString(key, value.toJson())
        }
        editor.apply()
    }

    inline fun <reified T : Any> clear(vararg restore: Pair<String, T>) {
        editor.clear()
        editor.apply()
        restore.forEach {
            save(it.first, it.second)
        }
    }

    fun clearAll() {
        editor.clear()
        editor.apply()
    }

    fun encode(plain: String): String {
        val b64encoded = Base64.encodeToString(plain.toByteArray(), Base64.DEFAULT)

        // Reverse the string
        val reverse = StringBuffer(b64encoded).reverse().toString()

        val tmp = kotlin.text.StringBuilder()
        val offset = 4
        for (element in reverse) {
            tmp.append((element.code + offset).toChar())
        }
        return tmp.toString()
    }

    fun decode(secret: String): String {
        val tmp = kotlin.text.StringBuilder()
        val offset = 4
        for (element in secret) {
            tmp.append((element.code - offset).toChar())
        }

        val reversed = StringBuffer(tmp.toString()).reverse().toString()
        return String(Base64.decode(reversed, Base64.DEFAULT))
    }
}


inline fun <reified T> String?.fromJson(): T {
    val type = object : TypeToken<T>() {}.type
    return Gson().fromJson(this ?: "{}", type)
}
fun Any?.toJson(): String {
    return Gson().toJson(this)
}