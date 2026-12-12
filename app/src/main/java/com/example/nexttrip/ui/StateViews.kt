package com.example.nexttrip.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.nexttrip.ui.components.NextTripButton
import com.example.nexttrip.ui.theme.NextTripTheme

/** Centered spinner, or a message with an optional Retry button. Transparent: put it over a themed background. */
@Composable
fun StateView(message: String? = null, onRetry: (() -> Unit)? = null, modifier: Modifier = Modifier) {
    val c = NextTripTheme.colors
    Column(
        modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        if (message == null) CircularProgressIndicator(color = c.accentText)
        else Text(message, color = c.text, textAlign = TextAlign.Center)
        if (onRetry != null) NextTripButton("Retry", onRetry, Modifier.width(160.dp))
    }
}
