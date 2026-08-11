package com.example.aidldemo.client

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.aidldemo.client.ui.theme.ClientTheme
import com.example.aidldemo.common.IComputeService
import kotlin.concurrent.thread

class MainActivity : ComponentActivity() {

    companion object {
        private const val TAG = "AidlClient"
    }

    private var computeService: IComputeService? = null
    private var isBound by mutableStateOf(false)

    private var inputA by mutableStateOf("")
    private var inputB by mutableStateOf("")
    private var result by mutableStateOf("Press Compute to call the AIDL service")

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            computeService = IComputeService.Stub.asInterface(service)
            isBound = true
            Log.d(TAG, "Connected to ComputeService")
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            computeService = null
            isBound = false
            Log.d(TAG, "Disconnected from ComputeService")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ClientTheme {
                Scaffold { innerPadding ->
                    ClientScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        val intent = Intent("com.example.aidldemo.common.IComputeService").apply {
            setPackage("com.example.aidldemo.server")
        }
        bindService(intent, connection, Context.BIND_AUTO_CREATE)
    }

    override fun onStop() {
        super.onStop()
        if (isBound) {
            unbindService(connection)
            isBound = false
            computeService = null
        }
    }

    private fun performAdd() {
        val a = inputA.toIntOrNull()
        val b = inputB.toIntOrNull()
        if (a == null || b == null) {
            result = "Please enter valid integers"
            return
        }
        val service = computeService
        if (service == null) {
            result = "Not connected to server. Is the server app installed and running?"
            return
        }
        try {
            val sum = service.add(a, b)
            result = "$a + $b = $sum"
            Log.d(TAG, "add($a, $b) = $sum")
        } catch (e: Exception) {
            result = "Error: ${e.message}"
            Log.e(TAG, "AIDL call failed", e)
        }
    }

    private fun performParallelRequests() {
        val a = inputA.toIntOrNull()
        val b = inputB.toIntOrNull()
        if (a == null || b == null) {
            result = "Please enter valid integers"
            return
        }
        val service = computeService
        if (service == null) {
            result = "Not connected to server. Is the server app installed and running?"
            return
        }

        result = "Launching 50 parallel requests..."

        for (i in 1..50) {
            thread {
                try {
                    val ai = a + i
                    val bi = b + i
                    val sum = service.add(ai, bi)
                    runOnUiThread {
                        result = "Thread $i: $ai + $bi = $sum\n$result"
                    }
                    Log.d(TAG, "Thread $i add($ai, $bi) = $sum")
                } catch (e: Exception) {
                    runOnUiThread {
                        result = "Thread $i: Error: ${e.message}\n$result"
                    }
                    Log.e(TAG, "AIDL parallel call failed", e)
                }
            }
        }
    }

    @Composable
    fun ClientScreen(modifier: Modifier = Modifier) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "AIDL Client",
                style = MaterialTheme.typography.headlineLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (isBound) "✅ Connected to server" else "❌ Not connected",
                style = MaterialTheme.typography.bodyMedium,
                color = if (isBound) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.error
            )

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = inputA,
                onValueChange = { inputA = it },
                label = { Text("Number A") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = inputB,
                onValueChange = { inputB = it },
                label = { Text("Number B") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { performAdd() },
                enabled = isBound,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Compute A + B")
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { performParallelRequests() },
                enabled = isBound,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Launch 50 parallel requests")
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = result,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}
