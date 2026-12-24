package org.example.travelingapp.ui.screens.hotels

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil3.compose.SubcomposeAsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import org.example.travelingapp.R
import org.example.travelingapp.domain.entities.Address
import org.example.travelingapp.domain.entities.Coordinate
import org.example.travelingapp.domain.entities.Features
import org.example.travelingapp.domain.entities.GuestReviews
import org.example.travelingapp.domain.entities.Hotel
import org.example.travelingapp.domain.entities.OptimizedThumbUrls
import org.example.travelingapp.domain.entities.Price
import org.example.travelingapp.domain.entities.RatePlan
import org.example.travelingapp.ui.components.TravelBannerTone
import org.example.travelingapp.ui.components.TravelChipRow
import org.example.travelingapp.ui.components.TravelEditorialBlock
import org.example.travelingapp.ui.components.TravelFilterChip
import org.example.travelingapp.ui.components.TravelHairlineRow
import org.example.travelingapp.ui.components.TravelInlineBanner
import org.example.travelingapp.ui.components.TravelLoader
import org.example.travelingapp.ui.components.TravelText
import org.example.travelingapp.ui.components.TravelVerticalSpacer
import org.example.travelingapp.ui.theme.Dimens
import org.example.travelingapp.ui.theme.TravelMonoFamily
import org.example.travelingapp.ui.theme.TravelingAppTheme

@Composable
fun HotelsScreen(viewModel: HotelsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    HotelsContent(
        state = state,
        onHotelClick = { hotel ->
            Toast.makeText(context, hotel.address.locality, Toast.LENGTH_SHORT).show()
        }
    )
}

@Composable
private fun HotelsContent(
    state: HotelsUiState,
    onHotelClick: (Hotel) -> Unit
) {
    var selectedFilter by rememberSaveable { mutableStateOf(HotelFilter.All) }
    val filteredHotels = state.hotels.filter(selectedFilter::matches)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Dimens.screenPadding)
    ) {
        item {
            TravelVerticalSpacer(Dimens.spacingMd)
            TravelEditorialBlock(
                kicker = stringResource(R.string.hotels_kicker),
                title = stringResource(R.string.hotels_title),
                accent = stringResource(R.string.hotels_title_accent),
                sub = stringResource(R.string.hotels_results_count, filteredHotels.size)
            )
            TravelVerticalSpacer(Dimens.spacingLg)
            HotelFilters(
                selectedFilter = selectedFilter,
                onFilterSelected = { selectedFilter = it }
            )
            TravelVerticalSpacer(Dimens.spacingMd)
        }

        if (!state.errorMessage.isNullOrBlank()) {
            item {
                TravelInlineBanner(
                    title = stringResource(R.string.hotels_error_title),
                    body = state.errorMessage,
                    tone = TravelBannerTone.Error
                )
                TravelVerticalSpacer(Dimens.spacingMd)
            }
        }

        if (state.isLoading && state.hotels.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Dimens.spacingXl),
                    contentAlignment = Alignment.Center
                ) {
                    TravelLoader()
                }
            }
        }

        if (!state.isLoading && filteredHotels.isEmpty()) {
            item {
                TravelText(
                    text = stringResource(R.string.hotels_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = Dimens.spacingLg)
                )
            }
        }

        items(filteredHotels, key = { it.id }) { hotel ->
            HotelRow(hotel) { onHotelClick(hotel) }
        }

        item { TravelVerticalSpacer(Dimens.screenBottomPadding) }
    }
}

@Composable
private fun HotelFilters(
    selectedFilter: HotelFilter,
    onFilterSelected: (HotelFilter) -> Unit
) {
    TravelChipRow {
        HotelFilter.entries.forEach { filter ->
            TravelFilterChip(
                textRes = filter.labelRes,
                selected = selectedFilter == filter,
                onClick = { onFilterSelected(filter) }
            )
        }
    }
}

/** Editorial hotel row: 96dp thumb · title · location mono · price mono right-aligned. */
@Composable
private fun HotelRow(hotel: Hotel, onClick: () -> Unit) {
    val context = LocalContext.current
    TravelHairlineRow(
        onClick = onClick,
        leading = {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(context)
                    .data(hotel.optimizedThumbUrls.srpDesktop)
                    .crossfade(300)
                    .build(),
                contentDescription = hotel.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(Dimens.radiusXs))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                loading = {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        TravelLoader()
                    }
                }
            )
        },
        trailing = {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "€ ${hotel.ratePlan.price.current}",
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = TravelMonoFamily),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = stringResource(R.string.hotels_per_night).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    ) {
        Text(
            text = hotel.address.streetAddress,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = hotel.address.locality.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "★ ${hotel.guestReviews.rating}",
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = TravelMonoFamily),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private enum class HotelFilter(val labelRes: Int) {
    All(R.string.hotels_filter_all),
    Marrakech(R.string.hotels_filter_marrakech),
    Desert(R.string.hotels_filter_desert);

    fun matches(hotel: Hotel): Boolean = when (this) {
        All -> true
        Marrakech -> hotel.searchText().contains("marrakech")
        Desert -> {
            val searchText = hotel.searchText()
            searchText.contains("desert") || searchText.contains("merzouga")
        }
    }
}

private fun Hotel.searchText(): String = listOf(
    name,
    address.streetAddress,
    address.locality,
    address.countryName,
    neighbourhood
).joinToString(" ").lowercase()

@Preview(showBackground = true, name = "Hotels")
@Composable
private fun HotelsContentPreview() {
    TravelingAppTheme {
        HotelsContent(
            state = HotelsUiState(
                hotels = listOf(
                    previewHotel(
                        id = 1,
                        name = "Riad Yasmine",
                        street = "Riad Yasmine",
                        locality = "Marrakech · Medina",
                        price = "124",
                        rating = "4.8"
                    ),
                    previewHotel(
                        id = 2,
                        name = "Hotel Sahara View",
                        street = "Hotel Sahara View",
                        locality = "Merzouga · Desert",
                        price = "92",
                        rating = "4.9"
                    )
                ),
                isLoading = false
            ),
            onHotelClick = {}
        )
    }
}

private fun previewHotel(
    id: Int,
    name: String,
    street: String,
    locality: String,
    price: String,
    rating: String
) = Hotel(
    id = id,
    name = name,
    starRating = 4,
    address = Address(
        streetAddress = street,
        extendedAddress = null,
        locality = locality,
        postalCode = "00000",
        region = "Preview",
        countryName = "Morocco",
        countryCode = "MA",
        obfuscate = false
    ),
    guestReviews = GuestReviews(
        unformattedRating = rating.toDouble(),
        rating = rating,
        total = 120,
        scale = 5,
        badge = null,
        badgeText = null
    ),
    ratePlan = RatePlan(
        price = Price(current = price, exactCurrent = price.toDouble(), old = null),
        features = Features(paymentPreference = false, noCCRequired = false)
    ),
    neighbourhood = "Preview",
    coordinate = Coordinate(lat = 0.0, lon = 0.0),
    providerType = "preview",
    supplierHotelId = id,
    isAlternative = false,
    optimizedThumbUrls = OptimizedThumbUrls(srpDesktop = "")
)
