package com.manekelsa.app.data.model

import com.google.firebase.firestore.PropertyName

data class Worker(
    val id: String = "",
    val name: String = "",
    val skillKey: String = "cleaning",
    val area: String = "",
    val rateDaily: Int = 0,
    val rateTwoHour: Int = 0,
    val workingHours: String = "full_day",
    val gender: String = "Any",
    val distanceKm: Float = 0f,
    val rating: Float = 5.0f,
    val reviewCount: Int = 0,
    val phoneNumber: String = "",
    val verified: Boolean = false,
    @get:PropertyName("isAvailable")
    @set:PropertyName("isAvailable")
    var isAvailable: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
) {
    val proximityLabel: String
        get() = if (distanceKm < 1f) {
            "${(distanceKm * 1000).toInt()} m"
        } else {
            String.format("%.1f km", distanceKm)
        }

    val rateDisplay: String
        get() = "₹$rateDaily/day"
}
