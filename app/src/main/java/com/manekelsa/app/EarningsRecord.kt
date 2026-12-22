package com.manekelsa.app

import com.google.firebase.firestore.PropertyName

data class EarningsRecord(
    val id: String = "",
    val rate: Float = 0f,

    // Mapping the field "type of work" from Firebase to typeOfWork in Kotlin
    @get:PropertyName("type of work")
    @set:PropertyName("type of work")
    var typeOfWork: String = "",

    // Mapping the field "working hours" from Firebase to workingHours in Kotlin
    @get:PropertyName("working hours")
    @set:PropertyName("working hours")
    var workingHours: String = "",

    val labourId: String = "",
    val contractorName: String = "",
    val area: String = "",
    val dateMillis: Long = System.currentTimeMillis()
)
