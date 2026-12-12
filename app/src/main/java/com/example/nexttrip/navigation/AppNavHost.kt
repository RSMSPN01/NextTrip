package com.example.nexttrip.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.nexttrip.ui.auth.AuthScreen
import com.example.nexttrip.ui.booking.BookingViewModel
import com.example.nexttrip.ui.booking.BusDetailsScreen
import com.example.nexttrip.ui.components.NavTab
import com.example.nexttrip.ui.components.NextTripBottomBar
import com.example.nexttrip.ui.home.HomeScreen
import com.example.nexttrip.ui.mybookings.MyBookingsScreen
import com.example.nexttrip.ui.passenger.PassengerScreen
import com.example.nexttrip.ui.payment.PaymentScreen
import com.example.nexttrip.ui.profile.ProfileScreen
import com.example.nexttrip.ui.results.ResultsScreen
import com.example.nexttrip.ui.ticket.TicketScreen

private fun NavTab.route(): Any = when (this) {
    NavTab.Home -> Home
    NavTab.Bookings -> MyBookings
    NavTab.Profile -> Profile
}

@Composable
fun AppNavHost(startLoggedIn: Boolean) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val selectedTab = NavTab.entries.firstOrNull { destination?.hasRoute(it.route()::class) == true }

    fun goToTab(tab: NavTab) = navController.navigate(tab.route()) {
        popUpTo<Home> { saveState = true }
        launchSingleTop = true
        restoreState = true
    }

    // The floating bar overlays the content on the three tab screens only.
    Box(Modifier.fillMaxSize()) {
        NavHost(navController, startDestination = if (startLoggedIn) Home else Login) {
            composable<Login> {
                AuthScreen(
                    isSignUp = false,
                    onSuccess = { navController.navigate(Home) { popUpTo<Login> { inclusive = true } } },
                    onSwitchMode = { navController.navigate(Signup) },
                )
            }
            composable<Signup> {
                AuthScreen(
                    isSignUp = true,
                    onSuccess = { navController.navigate(Home) { popUpTo<Login> { inclusive = true } } },
                    onSwitchMode = { navController.popBackStack() },
                )
            }
            composable<Home> {
                HomeScreen(
                    onSearch = { from, to, date -> navController.navigate(Results(from, to, date)) },
                    onOpenTicket = { navController.navigate(Ticket(it)) },
                    onProfile = { goToTab(NavTab.Profile) },
                )
            }
            composable<Results> {
                ResultsScreen(onSelectBus = { navController.navigate(BusDetails(it)) }, onBack = { navController.popBackStack() })
            }
            // One BookingViewModel is shared by every screen in this graph and dies with it.
            navigation<BookingGraph>(startDestination = BusDetails("")) {
                composable<BusDetails> { entry ->
                    BusDetailsScreen(
                        tripId = entry.toRoute<BusDetails>().tripId,
                        viewModel = bookingViewModel(navController, entry),
                        onContinue = { navController.navigate(Passenger) },
                        onBack = { navController.popBackStack() },
                    )
                }
                composable<Passenger> { entry ->
                    PassengerScreen(
                        viewModel = bookingViewModel(navController, entry),
                        onContinue = { navController.navigate(Payment) },
                        onMissingSeats = { navController.popBackStack<BusDetails>(inclusive = false) },
                        onBack = { navController.popBackStack() },
                    )
                }
                composable<Payment> { entry ->
                    PaymentScreen(
                        viewModel = bookingViewModel(navController, entry),
                        onBack = { navController.popBackStack() },
                        // Clears Results and the whole booking graph, so Back from Confirmation lands on Home.
                        onConfirmed = { navController.navigate(Confirmation(it)) { popUpTo<Home>() } },
                        onSeatsUnavailable = { navController.popBackStack<BusDetails>(inclusive = false) },
                        onMissingSeats = { navController.popBackStack<BusDetails>(inclusive = false) },
                    )
                }
            }
            composable<Confirmation> { TicketScreen(onHome = { navController.popBackStack<Home>(inclusive = false) }) }
            composable<MyBookings> { MyBookingsScreen(onOpenTicket = { navController.navigate(Ticket(it)) }) }
            composable<Ticket> {
                TicketScreen(onHome = { navController.popBackStack() }, fromBookings = true)
            }
            composable<Profile> {
                ProfileScreen(onLogout = {
                    navController.navigate(Login) { popUpTo(navController.graph.id) { inclusive = true } }
                })
            }
        }
        if (selectedTab != null) {
            NextTripBottomBar(selectedTab, ::goToTab, Modifier.align(Alignment.BottomCenter))
        }
    }
}

@Composable
private fun bookingViewModel(navController: NavController, entry: NavBackStackEntry): BookingViewModel {
    val graphEntry = remember(entry) { navController.getBackStackEntry<BookingGraph>() }
    return hiltViewModel(graphEntry)
}
