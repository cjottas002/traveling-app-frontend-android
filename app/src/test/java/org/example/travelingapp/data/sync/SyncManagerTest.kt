package org.example.travelingapp.data.sync

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.example.travelingapp.data.local.daos.PendingOperationDao
import org.example.travelingapp.data.local.entities.PendingOperationEntity
import org.example.travelingapp.data.remote.dto.LoginRequest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class SyncManagerTest {

    private val pendingOperationDao = mockk<PendingOperationDao>(relaxed = true)
    private val context = mockk<Context>()
    private val workManager = mockk<WorkManager>(relaxed = true)
    private val syncManager = SyncManager(pendingOperationDao, context)

    @Before
    fun setUp() {
        mockkObject(WorkManager.Companion)
        every { WorkManager.getInstance(context) } returns workManager
    }

    @After
    fun tearDown() = unmockkObject(WorkManager.Companion)

    @Test
    fun `enqueue stores the operation as JSON and schedules the sync`() = runTest {
        syncManager.enqueue("CREATE", "Destination", "d-1", LoginRequest("john", "123"))

        coVerify {
            pendingOperationDao.insert(
                match {
                    it.operationType == "CREATE" && it.entityType == "Destination" && it.entityId == "d-1" &&
                        it.payload == """{"username":"john","password":"123"}"""
                }
            )
        }
        verify {
            workManager.enqueueUniqueWork(
                "sync_pending_operations", ExistingWorkPolicy.REPLACE, any<OneTimeWorkRequest>()
            )
        }
    }

    @Test
    fun `enqueue stores an empty object when there is no payload`() = runTest {
        syncManager.enqueue("DELETE", "Destination", "d-1")

        coVerify { pendingOperationDao.insert(match { it.payload == "{}" }) }
    }

    @Test
    fun `pendingEntityIds returns each entity of the type once`() = runTest {
        coEvery { pendingOperationDao.getAll() } returns listOf(
            PendingOperationEntity(1, "CREATE", "Destination", "d-1", "{}"),
            PendingOperationEntity(2, "UPDATE", "Destination", "d-1", "{}"),
            PendingOperationEntity(3, "CREATE", "Other", "o-1", "{}"),
        )

        assertEquals(listOf("d-1"), syncManager.pendingEntityIds("Destination"))
    }

    @Test
    fun `observePendingCount follows the queue`() = runTest {
        every { pendingOperationDao.observeCount() } returns flowOf(3)

        assertEquals(3, syncManager.observePendingCount().first())
    }
}
