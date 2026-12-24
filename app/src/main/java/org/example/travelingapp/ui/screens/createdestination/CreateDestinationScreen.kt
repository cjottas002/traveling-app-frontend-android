package org.example.travelingapp.ui.screens.createdestination

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import org.example.travelingapp.R
import org.example.travelingapp.domain.entities.DestinationCategories
import org.example.travelingapp.domain.entities.DestinationDraft
import org.example.travelingapp.ui.components.TravelBannerTone
import org.example.travelingapp.ui.components.TravelDropdown
import org.example.travelingapp.ui.components.TravelEditorialBlock
import org.example.travelingapp.ui.components.TravelInlineBanner
import org.example.travelingapp.ui.components.TravelLoader
import org.example.travelingapp.ui.components.TravelPrimaryButton
import org.example.travelingapp.ui.components.TravelScaffold
import org.example.travelingapp.ui.components.TravelTextField
import org.example.travelingapp.ui.components.TravelToolBar
import org.example.travelingapp.ui.components.TravelVerticalSpacer
import org.example.travelingapp.ui.theme.Dimens
import org.example.travelingapp.ui.theme.TravelingAppTheme

@Composable
fun CreateDestinationScreen(
    onBack: () -> Unit,
    viewModel: CreateDestinationViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                CreateDestinationUiEvent.Created -> onBack()
                is CreateDestinationUiEvent.Error ->
                    Toast.makeText(context, event.message.resolve(context), Toast.LENGTH_SHORT).show()
            }
        }
    }

    TravelScaffold(
        topBar = {
            TravelToolBar(
                showBack = true,
                titleRes = R.string.create_destination,
                onBackClicked = onBack
            )
        }
    ) { innerPadding ->
        CreateDestinationContent(
            state = state,
            onDraftChanged = viewModel::onDraftChange,
            onCreate = viewModel::submit,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
private fun CreateDestinationContent(
    state: CreateDestinationUiState,
    onDraftChanged: (DestinationDraft) -> Unit,
    onCreate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val draft = state.draft

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Dimens.spacingMd)
    ) {
        TravelEditorialBlock(
            kicker = stringResource(R.string.create_destination_kicker),
            title = stringResource(R.string.create_destination_title),
            accent = stringResource(R.string.create_destination_title_accent),
            sub = stringResource(R.string.create_destination_subtitle)
        )
        TravelVerticalSpacer(Dimens.spacingLg)
        TravelInlineBanner(
            titleRes = R.string.create_destination_required_fields,
            tone = TravelBannerTone.Info
        )
        TravelVerticalSpacer(Dimens.spacingLg)

        TravelTextField(
            value = draft.name,
            onValueChange = { onDraftChanged(draft.copy(name = it)) },
            labelRes = R.string.destination_name,
            leadingIconRes = R.drawable.common_ic_castle
        )
        TravelVerticalSpacer(Dimens.spacingSm)
        TravelTextField(
            value = draft.country,
            onValueChange = { onDraftChanged(draft.copy(country = it)) },
            labelRes = R.string.destination_country
        )
        TravelVerticalSpacer(Dimens.spacingSm)
        TravelDropdown(
            value = draft.category,
            labelRes = R.string.destination_category,
            options = DestinationCategories.all,
            onSelected = { onDraftChanged(draft.copy(category = it)) }
        )
        TravelVerticalSpacer(Dimens.spacingSm)
        TravelTextField(
            value = draft.description,
            onValueChange = { onDraftChanged(draft.copy(description = it)) },
            labelRes = R.string.destination_description
        )
        TravelVerticalSpacer(Dimens.spacingSm)
        TravelTextField(
            value = draft.imageUrl,
            onValueChange = { onDraftChanged(draft.copy(imageUrl = it)) },
            labelRes = R.string.destination_image_url
        )
        TravelVerticalSpacer(Dimens.spacingLg)

        if (state.isSaving) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = Dimens.spacingMd),
                contentAlignment = Alignment.Center
            ) {
                TravelLoader(color = MaterialTheme.colorScheme.secondary)
            }
        }

        TravelPrimaryButton(
            textRes = R.string.create_destination,
            enabled = state.canCreate,
            onClick = onCreate
        )
    }
}

@Preview(showBackground = true, name = "Create destination")
@Composable
private fun CreateDestinationContentPreview() {
    TravelingAppTheme {
        CreateDestinationContent(
            state = CreateDestinationUiState(
                draft = DestinationDraft(
                    name = "Atlas en otoño",
                    description = "Montañas, riads y rutas lentas.",
                    country = "Morocco",
                    imageUrl = "local:destination_alps",
                    category = "mountain"
                )
            ),
            onDraftChanged = {},
            onCreate = {}
        )
    }
}
