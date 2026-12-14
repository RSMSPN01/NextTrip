package com.example.nexttrip.ui.profile

import com.example.nexttrip.data.model.UserProfile
import com.example.nexttrip.data.repository.AuthRepository
import com.example.nexttrip.data.repository.SettingsRepository
import com.example.nexttrip.data.repository.ThemeMode
import com.example.nexttrip.data.repository.UserRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {
    private val users = object : UserRepository {
        override suspend fun getProfile() = Result.success(UserProfile(name = "Asha"))
        override suspend fun updateProfile(name: String, phone: String) = Result.success(Unit)
    }
    private val settings = mockk<SettingsRepository> { every { themeMode } returns flowOf(ThemeMode.System) }

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    @Test fun messageShown_clearsSaveMessage() {
        val vm = ProfileViewModel(mockk<AuthRepository>(), users, settings)
        vm.save()
        assertEquals("Profile saved", vm.state.value.message)
        vm.messageShown()
        assertNull(vm.state.value.message)
    }
}
