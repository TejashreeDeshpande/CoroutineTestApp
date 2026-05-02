package com.example.coroutinetestapp.examples

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*

@Composable
fun LaunchDelayExample() {
    var status by remember { mutableStateOf("Press button to start") }
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = status, style = MaterialTheme.typography.bodyLarge)
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = {
            scope.launch {
                status = "Coroutine started..."
                delay(2000) // Non-blocking delay
                status = "Coroutine finished after 2 seconds!"
            }
        }) {
            Text("Run launch + delay")
        }
        Text(
            text = "Explanation: 'launch' starts a new coroutine without blocking the current thread. 'delay' suspends the coroutine for a specific time without blocking the thread.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
fun AsyncAwaitExample() {
    var result by remember { mutableStateOf("Result will appear here") }
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = result, style = MaterialTheme.typography.bodyLarge)
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = {
            scope.launch {
                result = "Fetching data..."
                val deferred1 = async { 
                    delay(1000)
                    "Data 1"
                }
                val deferred2 = async {
                    delay(1500)
                    "Data 2"
                }
                val r1 = deferred1.await()
                val r2 = deferred2.await()
                result = "Got: $r1 and $r2"
            }
        }) {
            Text("Run async + await")
        }
        Text(
            text = "Explanation: 'async' is used when you need a result back. It returns a Deferred. 'await()' suspends until the result is ready. Using multiple async blocks allows for parallel execution.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}
