package com.example.aidldemo.server

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import com.example.aidldemo.common.IComputeService

class ComputeService : Service() {

    private val binder = object : IComputeService.Stub() {
        override fun add(a: Int, b: Int): Int {
            Log.d("ComputeService", "add($a, $b) called from pid=${getCallingPid()}, uid=${getCallingUid()}")
            return a + b
        }
    }

    override fun onBind(intent: Intent?): IBinder {
        Log.d("ComputeService", "onBind called")
        return binder
    }
}
