package com.example.coroutinetestapp.examples

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*

@Composable
fun DispatchersExample() {
    var log by remember { mutableStateOf("Logs:") }
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = log, style = MaterialTheme.typography.bodySmall)
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = {
            log = "Starting..."
            scope.launch {
                withContext(Dispatchers.Default) {
                    val threadName = Thread.currentThread().name
                    log += "\nDefault (CPU bound): $threadName"
                }
                withContext(Dispatchers.IO) {
                    val threadName = Thread.currentThread().name
                    log += "\nIO (Network/Disk): $threadName"
                }
                withContext(Dispatchers.Main) {
                    val threadName = Thread.currentThread().name
                    log += "\nMain (UI): $threadName"
                }
            }
        }) {
            Text("Test Dispatchers")
        }
        Text(
            text = "Explanation: Dispatchers determine which thread the coroutine runs on. Main is for UI, IO is for disk/network, and Default is for CPU-intensive tasks.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
fun ExceptionHandlingExample() {
    var status by remember { mutableStateOf("Ready") }
    val scope = rememberCoroutineScope()
    val handler = CoroutineExceptionHandler { _, exception ->
        status = "Caught in Handler: ${exception.message}"
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = status, style = MaterialTheme.typography.bodyLarge)
        Spacer(modifier = Modifier.height(8.dp))
        Row {
            Button(onClick = {
                scope.launch {
                    try {
                        status = "Running try-catch..."
                        throw Exception("Try-Catch Error")
                    } catch (e: Exception) {
                        status = "Caught in Try-Catch: ${e.message}"
                    }
                }
            }) { Text("Try-Catch") }
            
            Spacer(modifier = Modifier.width(8.dp))
            
            Button(onClick = {
                // Use a separate scope or SupervisorJob to prevent app crash in some contexts
                CoroutineScope(Dispatchers.Main + handler).launch {
                    status = "Running Handler example..."
                    throw Exception("Handler Error")
                }
            }) { Text("Handler") }
        }
        Text(
            text = "Explanation: Exceptions in coroutines can be caught using standard try-catch or CoroutineExceptionHandler. Note that a failing child job cancels its parent unless a SupervisorJob is used.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
fun CancellationExample() {
    var progress by remember { mutableStateOf(0) }
    var status by remember { mutableStateOf("Press start") }
    val scope = rememberCoroutineScope()
    var job by remember { mutableStateOf<Job?>(null) }

    Column(modifier = Modifier.padding(16.dp)) {
        LinearProgressIndicator(
            progress = { progress / 10f },
            modifier = Modifier.fillMaxWidth()
        )
        Text(text = status)
        Row {
            Button(onClick = {
                job?.cancel()
                job = scope.launch {
                    status = "Working..."
                    for (i in 1..10) {
                        if (!isActive) break // Check for cancellation
                        progress = i
                        delay(500)
                    }
                    if (isActive) status = "Completed!" else status = "Cancelled!"
                }
            }) { Text("Start") }
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = { job?.cancel() }) { Text("Cancel") }
        }
        Text(
            text = "Explanation: Coroutines are cooperative. You should check for 'isActive' or use suspending functions like 'delay' which are cancellable. 'job.cancel()' stops the execution.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
fun TimeoutExample() {
    var status by remember { mutableStateOf("Press start") }
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = status)
        Button(onClick = {
            scope.launch {
                try {
                    status = "Starting task with 2s timeout..."
                    withTimeout(2000) {
                        delay(5000) // Task takes longer than timeout
                        status = "Task completed (should not happen)"
                    }
                } catch (e: TimeoutCancellationException) {
                    status = "Task timed out!"
                }
            }
        }) { Text("Run withTimeout") }
        Text(
            text = "Explanation: 'withTimeout' cancels the coroutine if it takes longer than the specified time, throwing a 'TimeoutCancellationException'.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
fun CallbackToCoroutineExample() {
    var status by remember { mutableStateOf("Ready") }
    val scope = rememberCoroutineScope()

    // Mock callback-based API
    fun fetchDataFromLegacyApi(callback: (String) -> Unit) {
        Thread {
            Thread.sleep(1000)
            callback("Data from Legacy API")
        }.start()
    }

    // Converting callback to suspending function
    suspend fun fetchData(): String = suspendCancellableCoroutine { continuation ->
        fetchDataFromLegacyApi { result ->
            continuation.resume(result, onCancellation = null)
        }
        continuation.invokeOnCancellation {
            // Cleanup on cancellation if needed
        }
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = status)
        Button(onClick = {
            scope.launch {
                status = "Fetching..."
                status = fetchData()
            }
        }) { Text("Convert Callback") }
        Text(
            text = "Explanation: 'suspendCancellableCoroutine' is used to convert callback-based APIs into suspending functions, allowing them to be used naturally with coroutines.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}
