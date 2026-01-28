package com.mlab.cutoff.service

import android.os.IBinder
import android.os.Parcel
import android.util.Log
import rikka.shizuku.Shizuku

@Suppress("ConstPropertyName")
object AdbService {
    private const val TAG = "AdbService"
    private const val TRANSACTION_newProcess = (IBinder.FIRST_CALL_TRANSACTION + 7)

    fun executeAdbCommand(command: String) : Boolean {
        val data = Parcel.obtain()
        val reply = Parcel.obtain()
        val binder: IBinder = Shizuku.getBinder() ?: return false

        try {
//            @Suppress("DEPRECATION")
//            if (Shizuku.newProcess(arrayOf("sh", "-c", command), null, null).waitFor() != 0) {
//                return false
//            }
            data.writeInterfaceToken("moe.shizuku.server.IShizukuService")
            data.writeStringArray(arrayOf("sh", "-c", command))
            data.writeString(null)
            data.writeString(null)

            return binder.transact(TRANSACTION_newProcess, data, reply, 0).apply {
                Log.d(TAG, "executeAdbCommand: $data, $reply")
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return false
        } finally {
            data.recycle()
            reply.recycle()
        }
    }
}
