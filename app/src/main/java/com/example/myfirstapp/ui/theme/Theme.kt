package com.example.myfirstapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

@Composable
fun MyFirstAppTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        content = content
    )
}