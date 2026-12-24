package org.example.travelingapp.ui.screens.destinationdetail

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.example.travelingapp.R
import org.example.travelingapp.domain.entities.Destination
import org.example.travelingapp.domain.exceptions.OfflineSessionException
import org.example.travelingapp.domain.usecases.DeleteDestinationUseCase
import org.example.travelingapp.domain.usecases.GetLocalDestinationUseCase
import org.example.travelingapp.domain.usecases.GetRemoteDestinationUseCase
import org.example.travelingapp.domain.usecases.UpdateDestinationUseCase
import org.example.travelingapp.support.DestinationMother
import org.example.travelingapp.support.MainDispatcherRule
import org.example.travelingapp.support.collectEmissions
import org.example.travelingapp.ui.model.UiMessage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class DestinationDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val getLocal = mockk<GetLocalDestinationUseCase>()
    private val getRemote = mockk<GetRemoteDestinationUseCase>()
    private val update = mockk<UpdateDestinationUseCase>(relaxed = true)
    private val delete = mockk<DeleteDestinationUseCase>(relaxed = true)
    private val viewModel = DestinationDetailViewModel(getLocal, getRemote, update, delete)

    @Before
    fun setUp() {
        coEvery { getLocal("d-1") } returns DestinationMother.destination(name = "Local")
        coEvery { getRemote("d-1") } returns null
    }

    @Test
    fun `shows the local destination when the API fails`() {
        coEvery { getRemote("d-1") } throws RuntimeException("offline")

        viewModel.loadIfNeeded("d-1")

        assertEquals("Local", viewModel.state.value.draft.name)
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun `prefers the destination of the API and loads it once`() {
        coEvery { getRemote("d-1") } returns DestinationMother.destination(name = "Remote")

        viewModel.loadIfNeeded("d-1")
        viewModel.loadIfNeeded("d-1")

        assertEquals("Remote", viewModel.state.value.draft.name)
        coVerify(exactly = 1) { getLocal("d-1") }
    }

    @Test
    fun `has no destination when it is not found`() {
        coEvery { getLocal("d-1") } returns null

        viewModel.loadIfNeeded("d-1")

        assertFalse(viewModel.state.value.hasDestination)
    }

    @Test
    fun `a late answer of the API does not replace what the user is typing`() {
        val answer = CompletableDeferred<Destination?>()
        coEvery { getRemote("d-1") } coAnswers { answer.await() }
        viewModel.loadIfNeeded("d-1")
        viewModel.startEdit()
        viewModel.onDraftChange(DestinationMother.draft(name = "Typed"))

        answer.complete(DestinationMother.destination(name = "Remote"))

        assertEquals("Typed", viewModel.state.value.draft.name)
    }

    @Test
    fun `does not save what the API would reject`() = runTest {
        viewModel.loadIfNeeded("d-1")
        viewModel.onDraftChange(DestinationMother.draft(name = ""))

        viewModel.save()

        assertFalse(viewModel.state.value.canSave)
        coVerify(exactly = 0) { update(any(), any()) }
    }

    @Test
    fun `cancelEdit discards the changes`() {
        viewModel.loadIfNeeded("d-1")
        viewModel.startEdit()
        viewModel.onDraftChange(DestinationMother.draft(name = "Changed"))
        assertTrue(viewModel.state.value.isEditing)

        viewModel.cancelEdit()

        assertFalse(viewModel.state.value.isEditing)
        assertEquals("Local", viewModel.state.value.draft.name)
    }

    @Test
    fun `save and delete notify when they finish`() = runTest {
        val events = collectEmissions(viewModel.events)
        val draft = DestinationMother.draft(name = "Changed")
        viewModel.loadIfNeeded("d-1")
        viewModel.onDraftChange(draft)

        viewModel.save()
        viewModel.delete()

        assertEquals(listOf(DestinationDetailUiEvent.Saved, DestinationDetailUiEvent.Deleted), events)
        coVerify { update("d-1", draft) }
        coVerify { delete("d-1") }
    }

    @Test
    fun `save and delete explain why they fail`() = runTest {
        val events = collectEmissions(viewModel.events)
        coEvery { update(any(), any()) } throws OfflineSessionException()
        coEvery { delete(any()) } throws RuntimeException("database")
        viewModel.loadIfNeeded("d-1")

        viewModel.save()
        viewModel.delete()

        assertEquals(
            listOf(R.string.edit_destination_offline, R.string.delete_destination_error)
                .map { DestinationDetailUiEvent.Error(UiMessage.Resource(it)) },
            events
        )
    }
}
