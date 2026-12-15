package com.example.kharcha.ui.privacy

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppLockViewModelTest {
    private val context = InstrumentationRegistry.getInstrumentation().context

    @Before
    @After
    fun clearTestPreferences() {
        context.getSharedPreferences("kharcha_privacy", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun enablingRequiresSuccessfulAuthenticationAndPersistsAcrossLaunches() {
        val lock = AppLockViewModel(context)
        assertFalse(lock.beginAuthentication(LockRequest.Enable))

        lock.updateAvailability(BiometricAvailability.Available)
        assertTrue(lock.beginAuthentication(LockRequest.Enable))
        lock.authenticationEnded(error = null)
        assertFalse(lock.state.value.enabled)

        assertTrue(lock.beginAuthentication(LockRequest.Enable))
        lock.authenticationSucceeded()
        assertTrue(lock.state.value.enabled)
        assertFalse(lock.state.value.locked)
        assertTrue(AppLockViewModel(context).state.value.locked)
    }

    @Test
    fun canceledUnlockKeepsTheAppLockedAfterBackgrounding() {
        val lock = AppLockViewModel(context)
        lock.updateAvailability(BiometricAvailability.Available)
        assertTrue(lock.beginAuthentication(LockRequest.Enable))
        lock.authenticationSucceeded()
        lock.lockAfterBackground()

        assertTrue(lock.beginAuthentication(LockRequest.Unlock))
        lock.authenticationEnded(error = null)
        lock.disableLock()
        assertTrue(lock.state.value.locked)

        assertTrue(lock.beginAuthentication(LockRequest.Unlock))
        lock.authenticationSucceeded()
        lock.disableLock()
        assertFalse(AppLockViewModel(context).state.value.enabled)
    }
}
