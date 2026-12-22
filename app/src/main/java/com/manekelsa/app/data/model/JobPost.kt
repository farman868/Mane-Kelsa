package com.manekelsa.app.data.model

data class JobPost(
    val id: String = "",
    val contractorName: String = "",
    val contractorPhone: String = "",
    val skillKey: String = "cleaning",
    val workType: String = "",
    val area: String = "",
    val durationKey: String = "full_day",
    val rate: Int = 0,
    val genderPreference: String = "Any",
    val notes: String = "",
    val status: String = STATUS_OPEN,
    val acceptedByWorkerId: String = "",
    val acceptedByWorkerName: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val completedAt: Long = 0L
) {
    companion object {
        const val STATUS_OPEN = "Open"
        const val STATUS_ACCEPTED = "Accepted"
        const val STATUS_COMPLETED = "Completed"
    }
}
