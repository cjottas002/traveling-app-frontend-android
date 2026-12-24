package org.example.travelingapp.ui.screens.createdestination

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.example.travelingapp.R
import org.example.travelingapp.domain.exceptions.OfflineSessionException
import org.example.travelingapp.domain.usecases.CreateDestinationUseCase
import org.example.travelingapp.support.DestinationMother
import org.example.travelingapp.support.MainDispatcherRule
import org.example.travelingapp.support.collectEmissions
import org.example.travelingapp.ui.model.UiMessage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CreateDestinationViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val createDestination = mockk<CreateDestinationUseCase>(relaxed = true)
    private val viewModel = CreateDestinationViewModel(createDestination)
    private val draft = DestinationMother.draft()

    @Test
    fun `canCreate needs name, country and category`() {
        assertFalse(viewModel.state.value.canCreate)

        viewModel.onDraftChange(draft.copy(description = "", imageUrl = ""))
        assertTrue(viewModel.state.value.canCreate)

        viewModel.onDraftChange(draft.copy(category = ""))
        assertFalse(viewModel.state.value.canCreate)
    }

    @Test
    fun `submit creates the destination`() = runTest {
        val events = collectEmissions(viewModel.events)
        viewModel.onDraftChange(draft)

        viewModel.submit()

        assertEquals(listOf(CreateDestinationUiEvent.Created), events)
        assertFalse(viewModel.state.value.isSaving)
        coVerify { createDestination(draft) }
    }

    @Test
    fun `submit is ignored while it is saving`() {
        val pending = CompletableDeferred<Unit>()
        coEvery { createDestination(any()) } coAnswers { pending.await() }

        viewModel.submit()
        viewModel.submit()

        assertTrue(viewModel.state.value.isSaving)
        coVerify(exactly = 1) { createDestination(any()) }
        pending.complete(Unit)
    }

    @Test
    fun `submit explains that it needs an online session`() = runTest {
        val events = collectEmissions(viewModel.events)
        coEvery { createDestination(any()) } throws OfflineSessionException()

        viewModel.submit()

        assertEquals(
            listOf(CreateDestinationUiEvent.Error(UiMessage.Resource(R.string.create_destination_offline))),
            events
        )
        assertFalse(viewModel.state.value.isSaving)
    }
}
