package com.example.coroutinetestapp.examples

import androidx.compose.runtime.Composable

data class CoroutineExample(
    val title: String,
    val description: String,
    val content: @Composable () -> Unit
)
