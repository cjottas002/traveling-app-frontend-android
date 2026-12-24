package org.example.travelingapp.ui.screens.destinationdetail

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil3.compose.AsyncImage
import org.example.travelingapp.R
import org.example.travelingapp.domain.entities.DestinationCategories
import org.example.travelingapp.domain.entities.DestinationDraft
import org.example.travelingapp.ui.components.TravelDialog
import org.example.travelingapp.ui.components.TravelDropdown
import org.example.travelingapp.ui.components.TravelIconButton
import org.example.travelingapp.ui.components.TravelLoader
import org.example.travelingapp.ui.components.TravelPrimaryButton
import org.example.travelingapp.ui.components.TravelScaffold
import org.example.travelingapp.ui.components.TravelSecondaryButton
import org.example.travelingapp.ui.components.TravelText
import org.example.travelingapp.ui.components.TravelTextField
import org.example.travelingapp.ui.components.TravelToolBar
import org.example.travelingapp.ui.components.TravelVerticalSpacer
import org.example.travelingapp.ui.theme.Dimens
import org.example.travelingapp.ui.theme.TravelingAppTheme

@Composable
fun DestinationDetailScreen(destinationId: String, isAdmin: Boolean, onBack: () -> Unit, viewModel: DestinationDetailViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }
    var loadRequested by remember(destinationId) { mutableStateOf(false) }

    LaunchedEffect(destinationId) {
        loadRequested = true
        viewModel.loadIfNeeded(destinationId)
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                DestinationDetailUiEvent.Saved,
                DestinationDetailUiEvent.Deleted -> onBack()
                is DestinationDetailUiEvent.Error ->
                    Toast.makeText(context, event.message.resolve(context), Toast.LENGTH_SHORT).show()
            }
        }
    }

    TravelScaffold(
        topBar = {
            TravelToolBar(
                showBack = true,
                titleRes = if (state.isEditing) R.string.edit_destination else R.string.destination_detail,
                onBackClicked = onBack
            ) {
                if (isAdmin && !state.isEditing) {
                    TravelIconButton(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = null,
                        iconTint = MaterialTheme.colorScheme.secondary,
                        onClick = { showDeleteDialog = true }
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(Dimens.spacingMd)
        ) {
            when {
                (!loadRequested || state.isLoading) && !state.hasDestination -> DestinationLoadingState()
                !state.hasDestination -> DestinationEmptyState()
                state.isEditing && isAdmin -> DestinationEditContent(
                    draft = state.draft,
                    canSave = state.canSave,
                    onDraftChanged = viewModel::onDraftChange,
                    onCancel = viewModel::cancelEdit,
                    onSave = viewModel::save
                )
                else -> DestinationReadContent(
                    destination = state.draft,
                    isAdmin = isAdmin,
                    onEdit = viewModel::startEdit
                )
            }
        }
    }

    if (showDeleteDialog) {
        TravelDialog(
            onDismissRequest = { showDeleteDialog = false },
            titleRes = R.string.delete_destination,
            textRes = R.string.delete_destination_confirm,
            confirmTextRes = R.string.delete_destination,
            onConfirm = {
                showDeleteDialog = false
                viewModel.delete()
            },
            dismissTextRes = R.string.cancel,
            onDismiss = { showDeleteDialog = false }
        )
    }
}

@Preview(showBackground = true, name = "Destination detail - read")
@Composable
private fun DestinationReadContentPreview() {
    TravelingAppTheme {
        Column(modifier = Modifier.padding(Dimens.screenPadding)) {
            DestinationReadContent(
                destination = DestinationDraft(
                    name = "Atlas en otoño",
                    description = "Montañas, riads y rutas lentas para viajar sin prisa.",
                    country = "Morocco",
                    imageUrl = "local:destination_alps",
                    category = "mountain"
                ),
                isAdmin = true,
                onEdit = {}
            )
        }
    }
}

@Preview(showBackground = true, name = "Destination detail - edit")
@Composable
private fun DestinationEditContentPreview() {
    TravelingAppTheme {
        Column(modifier = Modifier.padding(Dimens.screenPadding)) {
            DestinationEditContent(
                draft = DestinationDraft(
                    name = "Cancun coast",
                    description = "A bright coastline for slow days.",
                    country = "Mexico",
                    imageUrl = "local:destination_cancun",
                    category = "beach"
                ),
                canSave = true,
                onDraftChanged = {},
                onCancel = {},
                onSave = {}
            )
        }
    }
}

@Composable
private fun DestinationLoadingState() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = Dimens.spacingXl),
        contentAlignment = Alignment.Center
    ) {
        TravelLoader()
    }
}

@Composable
private fun DestinationEmptyState() {
    TravelText(
        text = stringResource(R.string.destination_not_found),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(vertical = Dimens.spacingLg)
    )
}

@Composable
private fun DestinationReadContent(
    destination: DestinationDraft,
    isAdmin: Boolean,
    onEdit: () -> Unit
) {
    DestinationHeroImage(imageUrl = destination.imageUrl, contentDescription = destination.name)
    TravelVerticalSpacer(Dimens.spacingLg)

    TravelText(
        text = destination.country.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    TravelVerticalSpacer(Dimens.spacingXs)
    TravelText(
        text = destination.name,
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onBackground
    )
    if (destination.category.isNotBlank()) {
        TravelVerticalSpacer(Dimens.spacingXs)
        TravelText(
            text = destination.category.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary
        )
    }
    if (destination.description.isNotBlank()) {
        TravelVerticalSpacer(Dimens.spacingLg)
        TravelText(
            text = destination.description,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
    }

    if (isAdmin) {
        TravelVerticalSpacer(Dimens.spacingLg)
        TravelPrimaryButton(
            textRes = R.string.edit_destination,
            onClick = onEdit
        )
    }
}

@Composable
private fun DestinationEditContent(
    draft: DestinationDraft,
    canSave: Boolean,
    onDraftChanged: (DestinationDraft) -> Unit,
    onCancel: () -> Unit,
    onSave: () -> Unit
) {
    DestinationHeroImage(imageUrl = draft.imageUrl, contentDescription = draft.name)
    TravelVerticalSpacer(Dimens.spacingLg)
    TravelTextField(
        value = draft.name,
        onValueChange = { onDraftChanged(draft.copy(name = it)) },
        labelRes = R.string.destination_name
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

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Dimens.spacingSm)
    ) {
        TravelSecondaryButton(
            textRes = R.string.cancel,
            onClick = onCancel,
            modifier = Modifier.weight(1f)
        )
        TravelPrimaryButton(
            textRes = R.string.save,
            enabled = canSave,
            onClick = onSave,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun DestinationHeroImage(imageUrl: String, contentDescription: String) {
    if (imageUrl.isBlank()) return

    val context = LocalContext.current
    val modifier = Modifier
        .fillMaxWidth()
        .height(Dimens.cardImageHeight)
        .clip(RoundedCornerShape(Dimens.radiusSm))
        .background(MaterialTheme.colorScheme.surfaceVariant)

    if (imageUrl.startsWith("local:")) {
        val resName = imageUrl.removePrefix("local:")
        val resId = context.resources.getIdentifier(resName, "drawable", context.packageName)
        if (resId != 0) {
            Image(
                painter = painterResource(id = resId),
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = ContentScale.Crop
            )
        }
    } else {
        AsyncImage(
            model = imageUrl,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
    }
}
