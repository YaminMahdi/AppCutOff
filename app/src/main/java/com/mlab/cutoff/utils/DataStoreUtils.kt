package com.mlab.cutoff.utils

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.mlab.cutoff.CutOffApplication
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

// Create the DataStore instance


val datastore by lazy { CutOffApplication.instance.datastore }

object PrefKeys {
    const val APPS = "APPS"
}

@Suppress("unused")
class DataStoreUtils(applicationContext: Context) {
    val Context.dataStore by preferencesDataStore(
        name = "${CutOffApplication.instance.packageName}_preferences"
    )
    val dataStore = applicationContext.dataStore

    // Synchronous read for compatibility (uses runBlocking)
    inline fun <reified T: Any> read(key: String, defValue: T): T {
        return runBlocking {
            dataStore.data.map { preferences ->
                when (T::class) {
                    String::class -> preferences[stringPreferencesKey(key)] ?: defValue as String
                    Int::class -> preferences[intPreferencesKey(key)] ?: defValue as Int
                    Long::class -> preferences[longPreferencesKey(key)] ?: defValue as Long
                    Double::class -> preferences[doublePreferencesKey(key)] ?: defValue as Double
                    Float::class -> preferences[floatPreferencesKey(key)] ?: defValue as Float
                    Boolean::class -> preferences[booleanPreferencesKey(key)] ?: defValue as Boolean
                    else -> {
                        val jsonString = preferences[stringPreferencesKey(key)] ?: "{}"
                        jsonString.fromJson<T>()
                    }
                }
            }.first() as T
        }
    }

    // Asynchronous suspend function for saving
    suspend inline fun <reified T : Any> saveAsync(key: String, value: T) {
        dataStore.edit { preferences ->
            when (T::class) {
                String::class -> preferences[stringPreferencesKey(key)] = value as String
                Int::class -> preferences[intPreferencesKey(key)] = value as Int
                Long::class -> preferences[longPreferencesKey(key)] = value as Long
                Double::class -> preferences[doublePreferencesKey(key)] = value as Double
                Float::class -> preferences[floatPreferencesKey(key)] = value as Float
                Boolean::class -> preferences[booleanPreferencesKey(key)] = value as Boolean
                else -> preferences[stringPreferencesKey(key)] = value.toJson()
            }
        }
    }

    // Synchronous save for compatibility (uses runBlocking)
    inline fun <reified T : Any> save(key: String, value: T) {
        runBlocking {
            saveAsync(key, value)
        }
    }

    // Flow-based read function
    inline fun <reified T : Any> readAsFlow(key: String, defValue: T): Flow<T> {
        return dataStore.data.map { preferences ->
            when (T::class) {
                String::class -> preferences[stringPreferencesKey(key)] ?: defValue as String
                Int::class -> preferences[intPreferencesKey(key)] ?: defValue as Int
                Long::class -> preferences[longPreferencesKey(key)] ?: defValue as Long
                Double::class -> preferences[doublePreferencesKey(key)] ?: defValue as Double
                Float::class -> preferences[floatPreferencesKey(key)] ?: defValue as Float
                Boolean::class -> preferences[booleanPreferencesKey(key)] ?: defValue as Boolean
                else -> {
                    val jsonString = preferences[stringPreferencesKey(key)] ?: return@map defValue
//                    Gson().fromJson(jsonString, object : TypeToken<T>() {}.type)
                    jsonString.fromJson<T>()
                }
            } as T
        }
    }

    // Clear with restore functionality
    suspend fun clearAsync(vararg restore: Pair<String, Any?>) {
        dataStore.edit { it.clear() }
        restore.forEach { (key, value) ->
            value?.let {
                when (it) {
                    is String -> dataStore.edit { pref -> pref[stringPreferencesKey(key)] = it }
                    is Int -> dataStore.edit { pref -> pref[intPreferencesKey(key)] = it }
                    is Long -> dataStore.edit { pref -> pref[longPreferencesKey(key)] = it }
                    is Double -> dataStore.edit { pref -> pref[doublePreferencesKey(key)] = it }
                    is Float -> dataStore.edit { pref -> pref[floatPreferencesKey(key)] = it }
                    is Boolean -> dataStore.edit { pref -> pref[booleanPreferencesKey(key)] = it }
                    else -> dataStore.edit { pref -> pref[stringPreferencesKey(key)] = it.toJson() }
                }
            }
        }
    }

    // Synchronous clear for compatibility
    fun clear(vararg restore: Pair<String, Any?>) {
        runBlocking {
            clearAsync(*restore)
        }
    }

    // Clear all data
    suspend fun clearAllAsync() {
        dataStore.edit { it.clear() }
    }

    // Synchronous clear all for compatibility
    fun clearAll() {
        runBlocking {
            clearAllAsync()
        }
    }

    fun encode(plain: String): String {
        val b64encoded = android.util.Base64.encodeToString(plain.toByteArray(), android.util.Base64.DEFAULT)
        val reverse = StringBuffer(b64encoded).reverse().toString()

        val tmp = StringBuilder()
        val offset = 4
        for (element in reverse) {
            tmp.append((element.code + offset).toChar())
        }
        return tmp.toString()
    }

    fun decode(secret: String): String {
        val tmp = StringBuilder()
        val offset = 4
        for (element in secret) {
            tmp.append((element.code - offset).toChar())
        }

        val reversed = StringBuffer(tmp.toString()).reverse().toString()
        return String(android.util.Base64.decode(reversed, android.util.Base64.DEFAULT))
    }
}

inline fun <reified T> String.fromJson(): T {
    return Gson().fromJson(this, T::class.java)
}

fun Any?.toJson(): String {
    return Gson().toJson(this)
}