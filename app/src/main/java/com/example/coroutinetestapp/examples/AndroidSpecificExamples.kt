package com.example.coroutinetestapp.examples

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow

@Composable
fun LifecycleAwareExample() {
    var status by remember { mutableStateOf("Lifecycle status") }
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            // This block runs when lifecycle is at least STARTED
            // and is cancelled when it drops below STARTED.
            try {
                status = "Collecting while STARTED..."
                flow {
                    while(true) {
                        emit(System.currentTimeMillis())
                        delay(1000)
                    }
                }.collect { time ->
                    status = "Last emission at $time (Alive while screen is visible)"
                }
            } finally {
                // This will log when the collector is cancelled (e.g. app backgrounded)
                println("Lifecycle-aware collection stopped")
            }
        }
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = status)
        Text(
            text = "Explanation: 'repeatOnLifecycle' is the recommended way to collect flows in Android. It automatically stops collecting when the UI is not visible (e.g., app in background) and resumes when it comes back, saving resources.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
fun CallbackFlowExample() {
    var status by remember { mutableStateOf("Waiting for updates...") }
    val scope = rememberCoroutineScope()

    // Mock API with registration
    class LegacySensor {
        var listener: ((Int) -> Unit)? = null
        fun start() { /* ... */ }
        fun stop() { /* ... */ }
    }

    fun sensorFlow(sensor: LegacySensor) = callbackFlow {
        val listener: (Int) -> Unit = { value ->
            trySend(value)
        }
        sensor.listener = listener
        sensor.start()
        
        // Keep the flow active until closed
        awaitClose {
            sensor.stop()
            sensor.listener = null
        }
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = status)
        Button(onClick = {
            scope.launch {
                val sensor = LegacySensor()
                sensorFlow(sensor).collect { value ->
                    status = "Sensor value: $value"
                }
            }
        }) { Text("Start CallbackFlow") }
        Text(
            text = "Explanation: 'callbackFlow' is used to convert callback-based streams (like location updates or sensor data) into a Flow. 'awaitClose' is crucial for cleaning up resources when the flow is cancelled.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}
