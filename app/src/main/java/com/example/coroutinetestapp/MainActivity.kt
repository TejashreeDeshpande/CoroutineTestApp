package com.example.coroutinetestapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.coroutinetestapp.examples.*
import com.example.coroutinetestapp.ui.theme.CoroutineTestAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CoroutineTestAppTheme {
                CoroutineApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoroutineApp() {
    val examples = listOf(
        CoroutineExample(
            "1. Launch & Delay",
            "Basic coroutine start and non-blocking delay. Shows how to perform background work without freezing the UI.",
            { LaunchDelayExample() }
        ),
        CoroutineExample(
            "2. Async & Await",
            "Running tasks in parallel and waiting for results. Ideal for fetching data from multiple sources simultaneously.",
            { AsyncAwaitExample() }
        ),
        CoroutineExample(
            "3. Dispatchers",
            "Switching between different thread pools (Main, IO, Default) to optimize resource usage.",
            { DispatchersExample() }
        ),
        CoroutineExample(
            "4. Exception Handling",
            "Handling errors using try-catch and CoroutineExceptionHandler to prevent app crashes.",
            { ExceptionHandlingExample() }
        ),
        CoroutineExample(
            "5. Cancellation",
            "Cooperative cancellation and Job management to stop unnecessary background work.",
            { CancellationExample() }
        ),
        CoroutineExample(
            "6. Timeout",
            "Using withTimeout to automatically cancel long-running tasks.",
            { TimeoutExample() }
        ),
        CoroutineExample(
            "7. Callback to Coroutine",
            "Converting legacy callback-based APIs to clean suspending functions using suspendCancellableCoroutine.",
            { CallbackToCoroutineExample() }
        ),
        CoroutineExample(
            "8. Basic Flow",
            "A cold stream that emits values sequentially. Used for reactive data streams.",
            { BasicFlowExample() }
        ),
        CoroutineExample(
            "9. StateFlow",
            "A hot stream that maintains state. Perfect for updating UI when data changes.",
            { StateFlowExample() }
        ),
        CoroutineExample(
            "10. SharedFlow",
            "A hot stream for events like navigation or showing snackbars.",
            { SharedFlowExample() }
        ),
        CoroutineExample(
            "11. Flow Operators",
            "Transforming data streams using map, filter, and other operators.",
            { FlowOperatorsExample() }
        ),
        CoroutineExample(
            "12. Flow Combine",
            "Joining multiple data streams together to react to multiple changes.",
            { FlowCombineExample() }
        ),
        CoroutineExample(
            "13. Flow Context (flowOn)",
            "Changing the execution context of flow emissions.",
            { FlowContextExample() }
        ),
        CoroutineExample(
            "14. Flow Terminal Operators",
            "Triggering flow collection and reducing streams to single values (reduce, fold).",
            { FlowTerminalExample() }
        ),
        CoroutineExample(
            "15. SupervisorScope",
            "Handling failures independently in child coroutines to prevent scope cancellation.",
            { SupervisorExample() }
        ),
        CoroutineExample(
            "16. Channels",
            "Communication between coroutines using send and receive pipes.",
            { ChannelExample() }
        ),
        CoroutineExample(
            "17. Mutex",
            "Mutual exclusion for protecting shared state from race conditions.",
            { MutexExample() }
        ),
        CoroutineExample(
            "18. Lifecycle Aware Collection",
            "Collecting flows safely in Android using repeatOnLifecycle to save resources.",
            { LifecycleAwareExample() }
        ),
        CoroutineExample(
            "19. CallbackFlow",
            "Converting callback-based streams (like sensor data) into Flows.",
            { CallbackFlowExample() }
        ),
        CoroutineExample(
            "20. Select",
            "Waiting for multiple suspending functions simultaneously.",
            { SelectExample() }
        ),
        CoroutineExample(
            "21. Yield",
            "Voluntarily giving up CPU to allow other coroutines to run.",
            { YieldExample() }
        )
    )

    var selectedExample by remember { mutableStateOf<CoroutineExample?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(selectedExample?.title ?: "Coroutine POC") },
                navigationIcon = {
                    if (selectedExample != null) {
                        IconButton(onClick = { selectedExample = null }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (selectedExample == null) {
                ExampleList(examples) { selectedExample = it }
            } else {
                Column(modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)) {
                    Text(
                        text = selectedExample!!.description,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(16.dp))
                    selectedExample!!.content()
                }
            }
        }
    }
}

@Composable
fun ExampleList(examples: List<CoroutineExample>, onExampleClick: (CoroutineExample) -> Unit) {
    LazyColumn {
        items(examples) { example ->
            ListItem(
                headlineContent = { Text(example.title) },
                supportingContent = { Text(example.description) },
                modifier = Modifier.clickable { onExampleClick(example) }
            )
            HorizontalDivider()
        }
    }
}
