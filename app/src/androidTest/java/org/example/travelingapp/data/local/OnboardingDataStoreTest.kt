package org.example.travelingapp.data.local

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OnboardingDataStoreTest {

    @Test
    fun complete_isRemembered() = runBlocking {
        val onboardingDataStore = OnboardingDataStore(InstrumentationRegistry.getInstrumentation().targetContext)

        onboardingDataStore.complete()

        assertTrue(onboardingDataStore.isCompleted.first())
    }
}
