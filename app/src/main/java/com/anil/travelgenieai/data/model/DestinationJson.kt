package com.anil.travelgenieai.data.model

/**
 * Matches `res/raw/popular_destinations.json`.
 *
 * @property imageUrl Remote `https://…` URL (load with Coil later), **or** a drawable/mipmap **resource name**
 * (no extension), e.g. `"photo_bali"` for `res/drawable/photo_bali.webp`. Resolved by `resolveLocalImageResId` in `util`.
 */
data class DestinationJson(
    val id: Int,
    val country: String,
    val destination: String,
    val city: String,
    val continent: String,
    val rating: Double,
    val estimatedBudget: Int,
    val currency: String,
    val bestSeason: String,
    val imageUrl: String,
    val attractions: List<String>
)
