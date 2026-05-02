package com.example.coroutinetestapp.examples

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.selects.select
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Composable
fun SupervisorExample() {
    var status by remember { mutableStateOf("Ready") }
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = status)
        Row {
            Button(onClick = {
                scope.launch {
                    try {
                        supervisorScope {
                            val child1 = launch {
                                delay(500)
                                throw Exception("Child 1 failed")
                            }
                            val child2 = launch {
                                delay(1000)
                                status = "Child 2 finished even though Child 1 failed"
                            }
                            child1.join()
                            child2.join()
                        }
                    } catch (e: Exception) {
                        // SupervisorScope handles child failures without cancelling siblings
                    }
                }
            }) { Text("Run SupervisorScope") }
        }
        Text(
            text = "Explanation: In a regular scope, if one child fails, the whole scope is cancelled. In a 'supervisorScope', a child's failure doesn't affect its siblings.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
fun ChannelExample() {
    val scope = rememberCoroutineScope()
    val channel = remember { Channel<Int>() }
    var receivedValue by remember { mutableStateOf(0) }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = "Received: $receivedValue")
        Row {
            Button(onClick = {
                scope.launch {
                    for (x in 1..5) {
                        channel.send(x * x)
                        delay(300)
                    }
                }
            }) { Text("Produce") }
            
            Spacer(modifier = Modifier.width(8.dp))
            
            Button(onClick = {
                scope.launch {
                    for (y in channel) {
                        receivedValue = y
                    }
                }
            }) { Text("Consume") }
        }
        Text(
            text = "Explanation: Channels provide a way to transfer a stream of values between coroutines. They are similar to BlockingQueues but with suspending operations instead of blocking.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
fun MutexExample() {
    var counter by remember { mutableStateOf(0) }
    val mutex = remember { Mutex() }
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = "Counter: $counter")
        Button(onClick = {
            repeat(100) {
                scope.launch {
                    mutex.withLock {
                        val current = counter
                        delay(1) // Force context switch
                        counter = current + 1
                    }
                }
            }
        }) {
            Text("Safe Increment (Mutex)")
        }
        Text(
            text = "Explanation: When multiple coroutines access shared mutable state, race conditions occur. 'Mutex' (mutual exclusion) ensures only one coroutine can execute the protected block at a time.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
@Composable
fun SelectExample() {
    var status by remember { mutableStateOf("Waiting for first response...") }
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = status)
        Button(onClick = {
            scope.launch {
                val chan1 = Channel<String>()
                val chan2 = Channel<String>()

                launch {
                    delay(1200)
                    chan1.send("Response from Server A")
                }
                launch {
                    delay(800)
                    chan2.send("Response from Server B")
                }

                status = select<String> {
                    chan1.onReceive { value -> value }
                    chan2.onReceive { value -> value }
                }
            }
        }) { Text("Run Select") }
        Text(
            text = "Explanation: The 'select' expression makes it possible to wait for multiple suspending functions simultaneously and select the first one that becomes available.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
fun YieldExample() {
    var log by remember { mutableStateOf("Click to start") }
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = log)
        Button(onClick = {
            log = "Starting..."
            scope.launch(Dispatchers.Default) {
                val job1 = launch {
                    repeat(5) { i ->
                        log += "\nJob 1: $i"
                        yield()
                    }
                }
                val job2 = launch {
                    repeat(5) { i ->
                        log += "\nJob 2: $i"
                        yield()
                    }
                }
                joinAll(job1, job2)
            }
        }) { Text("Run Yield") }
        Text(
            text = "Explanation: 'yield()' voluntarily gives up the CPU, allowing other coroutines on the same thread/dispatcher to run. It's useful for long-running CPU tasks to remain cooperative.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}
