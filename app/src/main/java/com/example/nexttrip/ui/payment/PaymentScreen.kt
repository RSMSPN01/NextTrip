package com.example.nexttrip.ui.payment

import androidx.compose.runtime.Composable
import com.example.nexttrip.ui.PlaceholderScreen

@Composable
fun PaymentScreen(onPay: () -> Unit) {
    PlaceholderScreen("Payment", "Confirmation" to onPay)
}
