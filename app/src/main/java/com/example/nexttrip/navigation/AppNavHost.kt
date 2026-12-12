package com.example.nexttrip.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.runtime.remember
import com.example.nexttrip.ui.booking.BookingViewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.nexttrip.ui.booking.BusDetailsScreen
import com.example.nexttrip.ui.confirmation.ConfirmationScreen
import com.example.nexttrip.ui.home.HomeScreen
import com.example.nexttrip.ui.auth.LoginScreen
import com.example.nexttrip.ui.auth.SignupScreen
import com.example.nexttrip.ui.mybookings.MyBookingsScreen
import com.example.nexttrip.ui.passenger.PassengerScreen
import com.example.nexttrip.ui.payment.PaymentScreen
import com.example.nexttrip.ui.profile.ProfileScreen
import com.example.nexttrip.ui.ticket.TicketScreen
import com.example.nexttrip.ui.results.ResultsScreen

private class Tab(val route: Any, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab(Home, "Home", Icons.Filled.Home),
    Tab(MyBookings, "Bookings", Icons.Filled.ConfirmationNumber),
    Tab(Profile, "Profile", Icons.Filled.Person),
)

@Composable
fun AppNavHost(startLoggedIn: Boolean) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val onTab = tabs.any { destination?.hasRoute(it.route::class) == true }

    Scaffold(
        bottomBar = {
            if (onTab) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = destination?.hasRoute(tab.route::class) == true,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo<Home> { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(tab.label) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(navController, startDestination = if (startLoggedIn) Home else Login, modifier = Modifier.padding(padding)) {
            composable<Login> {
                LoginScreen(
                    onSuccess = { navController.navigate(Home) { popUpTo<Login> { inclusive = true } } },
                    onSignup = { navController.navigate(Signup) },
                )
            }
            composable<Signup> {
                SignupScreen(
                    onSuccess = { navController.navigate(Home) { popUpTo<Login> { inclusive = true } } },
                    onLogin = { navController.popBackStack() },
                )
            }
            composable<Home> {
                HomeScreen(onSearch = { from, to, date -> navController.navigate(Results(from, to, date)) })
            }
            composable<Results> {
                ResultsScreen(onSelectBus = { navController.navigate(BusDetails(it)) })
            }
            // One BookingViewModel is shared by every screen in this graph and dies with it.
            navigation<BookingGraph>(startDestination = BusDetails("")) {
                composable<BusDetails> { entry ->
                    BusDetailsScreen(
                        tripId = entry.toRoute<BusDetails>().tripId,
                        viewModel = bookingViewModel(navController, entry),
                        onContinue = { navController.navigate(Passenger) },
                    )
                }
                composable<Passenger> { entry ->
                    PassengerScreen(
                        viewModel = bookingViewModel(navController, entry),
                        onContinue = { navController.navigate(Payment) },
                        onMissingSeats = { navController.popBackStack<BusDetails>(inclusive = false) },
                    )
                }
                composable<Payment> { entry ->
                    PaymentScreen(
                        viewModel = bookingViewModel(navController, entry),
                        // Clears Results and the whole booking graph, so Back from Confirmation lands on Home.
                        onConfirmed = { navController.navigate(Confirmation(it)) { popUpTo<Home>() } },
                        onSeatsUnavailable = { navController.popBackStack<BusDetails>(inclusive = false) },
                        onMissingSeats = { navController.popBackStack<BusDetails>(inclusive = false) },
                    )
                }
            }
            composable<Confirmation> {
                ConfirmationScreen(onDone = { navController.popBackStack<Home>(inclusive = false) })
            }
            composable<MyBookings> { MyBookingsScreen(onOpenTicket = { navController.navigate(Ticket(it)) }) }
            composable<Ticket> { TicketScreen() }
            composable<Profile> {
                ProfileScreen(onLogout = {
                    navController.navigate(Login) { popUpTo(navController.graph.id) { inclusive = true } }
                })
            }
        }
    }
}

@Composable
private fun bookingViewModel(navController: NavController, entry: NavBackStackEntry): BookingViewModel {
    val graphEntry = remember(entry) { navController.getBackStackEntry<BookingGraph>() }
    return hiltViewModel(graphEntry)
}
