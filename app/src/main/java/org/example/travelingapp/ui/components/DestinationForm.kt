package org.example.travelingapp.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import org.example.travelingapp.R
import org.example.travelingapp.domain.entities.DestinationCategories
import org.example.travelingapp.domain.entities.DestinationDraft
import org.example.travelingapp.ui.theme.Dimens
import org.example.travelingapp.ui.theme.TravelingAppTheme

/** Fields to create or edit a destination. */
@Composable
fun DestinationForm(
    draft: DestinationDraft,
    onDraftChanged: (DestinationDraft) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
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
    }
}

@Preview(showBackground = true, name = "Destination form")
@Composable
private fun DestinationFormPreview() {
    TravelingAppTheme {
        DestinationForm(
            draft = DestinationDraft(name = "Atlas", country = "Morocco", category = "mountain"),
            onDraftChanged = {},
            modifier = Modifier.padding(Dimens.screenPadding)
        )
    }
}
