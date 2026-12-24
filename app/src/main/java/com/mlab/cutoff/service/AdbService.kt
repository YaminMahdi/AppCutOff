package com.mlab.cutoff.service

import android.util.Log
import moe.shizuku.server.IShizukuService
import rikka.shizuku.Shizuku

object AdbService {
    private const val TAG = "AdbService"

    /** Runs a shell command through Shizuku and waits for it. Returns its exit code, or null if it couldn't run. */
    fun runCommand(command: String): Int? {
        val binder = Shizuku.getBinder() ?: return null
        return try {
            IShizukuService.Stub.asInterface(binder)
                .newProcess(arrayOf("sh", "-c", command), null, null)
                .waitFor()
                .also { Log.d(TAG, "\"$command\" exited with $it") }
        } catch (e: Exception) {
            Log.e(TAG, "\"$command\" failed", e)
            null
        }
    }

    fun executeAdbCommand(command: String): Boolean = runCommand(command) == 0
}
