package com.example.coroutinetestapp.examples

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

@Composable
fun BasicFlowExample() {
    val items = remember { mutableStateListOf<String>() }
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.padding(16.dp)) {
        Button(onClick = {
            items.clear()
            scope.launch {
                (1..5).asFlow()
                    .onEach { delay(500) }
                    .collect { value ->
                        items.add("Received: $value")
                    }
            }
        }) {
            Text("Start Flow")
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        LazyColumn(modifier = Modifier.height(150.dp)) {
            items(items) { item ->
                Text(item)
            }
        }

        Text(
            text = "Explanation: Flow is a cold stream. It doesn't start emitting values until it is collected. Here, we convert a range to a flow, delay each emission, and collect it in the UI.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
fun StateFlowExample() {
    // In a real app, this would be in a ViewModel
    val viewModelScope = rememberCoroutineScope()
    val _stateFlow = remember { MutableStateFlow(0) }
    val count by _stateFlow.collectAsState()

    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = "Count: $count", style = MaterialTheme.typography.headlineMedium)
        Button(onClick = {
            viewModelScope.launch {
                _stateFlow.value += 1
            }
        }) {
            Text("Increment StateFlow")
        }
        Text(
            text = "Explanation: StateFlow is a hot stream that always holds a state. It's ideal for UI state management. 'collectAsState' converts it into a Compose-observable state.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
fun SharedFlowExample() {
    val scope = rememberCoroutineScope()
    val _sharedFlow = remember { MutableSharedFlow<String>() }
    var lastEvent by remember { mutableStateOf("No events yet") }

    LaunchedEffect(Unit) {
        _sharedFlow.collect { event ->
            lastEvent = event
        }
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = "Last Event: $lastEvent")
        Button(onClick = {
            scope.launch {
                _sharedFlow.emit("Event at ${System.currentTimeMillis()}")
            }
        }) {
            Text("Emit Event")
        }
        Text(
            text = "Explanation: SharedFlow is a hot stream used for one-time events (like SnackBar or Navigation). Unlike StateFlow, it doesn't have an initial value or replay by default.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}
