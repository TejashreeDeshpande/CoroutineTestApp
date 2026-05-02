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
fun FlowOperatorsExample() {
    val items = remember { mutableStateListOf<String>() }
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.padding(16.dp)) {
        Button(onClick = {
            items.clear()
            scope.launch {
                (1..5).asFlow()
                    .map { it * it }
                    .filter { it % 2 == 0 }
                    .collect { value ->
                        items.add("Transformed: $value")
                    }
            }
        }) {
            Text("Run Map & Filter")
        }
        
        LazyColumn(modifier = Modifier.height(100.dp)) {
            items(items) { Text(it) }
        }

        Text(
            text = "Explanation: Flow operators like 'map' and 'filter' allow you to transform and filter streams of data before they reach the collector.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
fun FlowCombineExample() {
    var combinedValue by remember { mutableStateOf("Waiting...") }
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = combinedValue)
        Button(onClick = {
            scope.launch {
                val flow1 = flowOf("A", "B", "C").onEach { delay(400) }
                val flow2 = flowOf(1, 2, 3).onEach { delay(700) }
                
                flow1.combine(flow2) { s, i -> "$s$i" }
                    .collect { combinedValue = it }
            }
        }) {
            Text("Run Combine")
        }
        Text(
            text = "Explanation: 'combine' joins the latest values from two flows whenever either flow emits a new value.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
fun FlowContextExample() {
    var status by remember { mutableStateOf("Ready") }
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = status)
        Button(onClick = {
            scope.launch {
                flow {
                    emit("Running on ${Thread.currentThread().name}")
                }
                .flowOn(Dispatchers.Default) // Upstream runs on Default
                .collect { 
                    status = "Collected on ${Thread.currentThread().name}\n$it"
                }
            }
        }) {
            Text("Run flowOn")
        }
        Text(
            text = "Explanation: 'flowOn' changes the context (thread) in which the UPSTREAM of the flow is executed. Collection always happens in the collector's context.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
fun FlowTerminalExample() {
    var result by remember { mutableStateOf("Result: ") }
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = result)
        Button(onClick = {
            scope.launch {
                val sum = (1..5).asFlow()
                    .reduce { accumulator, value -> accumulator + value }
                result = "Sum of 1..5 is $sum"
            }
        }) {
            Text("Run Reduce")
        }
        Text(
            text = "Explanation: Terminal operators like 'reduce', 'fold', and 'toList' trigger the collection and produce a final result.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}
