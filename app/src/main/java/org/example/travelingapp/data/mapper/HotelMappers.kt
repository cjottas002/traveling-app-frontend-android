package org.example.travelingapp.data.mapper

import org.example.travelingapp.data.remote.dto.AddressDto
import org.example.travelingapp.data.remote.dto.CoordinateDto
import org.example.travelingapp.data.remote.dto.FeaturesDto
import org.example.travelingapp.data.remote.dto.GuestReviewsDto
import org.example.travelingapp.data.remote.dto.HotelDto
import org.example.travelingapp.data.remote.dto.PriceDto
import org.example.travelingapp.data.remote.dto.RatePlanDto
import org.example.travelingapp.domain.entities.Address
import org.example.travelingapp.domain.entities.Coordinate
import org.example.travelingapp.domain.entities.Features
import org.example.travelingapp.domain.entities.GuestReviews
import org.example.travelingapp.domain.entities.Hotel
import org.example.travelingapp.domain.entities.OptimizedThumbUrls
import org.example.travelingapp.domain.entities.Price
import org.example.travelingapp.domain.entities.RatePlan

fun HotelDto.toDomain(): Hotel =
    Hotel(
        id = id,
        name = name.orEmpty(),
        starRating = starRating,
        address = address.toDomain(),
        guestReviews = guestReviews.toDomain(),
        ratePlan = ratePlan.toDomain(),
        neighbourhood = neighbourhood.orEmpty(),
        coordinate = coordinate.toDomain(),
        providerType = providerType.orEmpty(),
        supplierHotelId = supplierHotelId,
        isAlternative = isAlternative,
        optimizedThumbUrls = OptimizedThumbUrls(srpDesktop = optimizedThumbUrls?.srpDesktop.orEmpty()),
    )

private fun AddressDto?.toDomain(): Address =
    Address(
        streetAddress = this?.streetAddress.orEmpty(),
        extendedAddress = this?.extendedAddress,
        locality = this?.locality.orEmpty(),
        postalCode = this?.postalCode.orEmpty(),
        region = this?.region.orEmpty(),
        countryName = this?.countryName.orEmpty(),
        countryCode = this?.countryCode.orEmpty(),
        obfuscate = this?.obfuscate ?: false,
    )

private fun GuestReviewsDto?.toDomain(): GuestReviews =
    GuestReviews(
        unformattedRating = this?.unformattedRating ?: 0.0,
        rating = this?.rating.orEmpty(),
        total = this?.total ?: 0,
        scale = this?.scale ?: 0,
        badge = this?.badge,
        badgeText = this?.badgeText,
    )

private fun RatePlanDto?.toDomain(): RatePlan =
    RatePlan(
        price = this?.price.toDomain(),
        features = this?.features.toDomain(),
    )

private fun PriceDto?.toDomain(): Price =
    Price(
        current = this?.current.orEmpty(),
        exactCurrent = this?.exactCurrent ?: 0.0,
        old = this?.old,
    )

private fun FeaturesDto?.toDomain(): Features =
    Features(
        paymentPreference = this?.paymentPreference ?: false,
        noCCRequired = this?.noCCRequired ?: false,
    )

private fun CoordinateDto?.toDomain(): Coordinate =
    Coordinate(
        lat = this?.lat ?: 0.0,
        lon = this?.lon ?: 0.0,
    )
