package com.manekelsa.app.data.model

enum class UserRole(val key: String) {
    WORKER("worker"),
    ADMIN("admin");

    companion object {
        fun fromKey(key: String?): UserRole? = values().firstOrNull { it.key == key }
    }
}

enum class SortOption {
    NEAREST,
    LOWEST_RATE,
    HIGHEST_RATING
}

object SkillKeys {
    const val ALL = "all"
    const val CLEANING = "cleaning"
    const val GARDENING = "gardening"
    const val PLUMBING = "plumbing"
    const val ELECTRICAL = "electrical"
    const val PAINTING = "painting"
    const val CARPENTRY = "carpentry"
    const val MASONRY = "masonry"
    const val HELPER = "helper"

    val selectable = listOf(
        CLEANING,
        GARDENING,
        PLUMBING,
        ELECTRICAL,
        PAINTING,
        CARPENTRY,
        MASONRY,
        HELPER
    )

    val filterOptions = listOf(ALL) + selectable

    fun normalize(raw: String): String = when (raw.trim().lowercase()) {
        "cleaning", "cleaning_skill", "skill_cleaning", "cleaner" -> CLEANING
        "gardening", "gardening_skill", "skill_gardener", "gardener" -> GARDENING
        "plumbing", "plumber" -> PLUMBING
        "electrical", "electrician" -> ELECTRICAL
        "painting", "painter" -> PAINTING
        "carpentry", "carpenter" -> CARPENTRY
        "masonry", "mason" -> MASONRY
        "helper", "labour", "general" -> HELPER
        else -> raw.trim().lowercase().ifEmpty { HELPER }
    }
}

object DurationKeys {
    const val ALL = "all"
    const val TWO_HOURS = "2_hours"
    const val HALF_DAY = "half_day"
    const val FULL_DAY = "full_day"

    val selectable = listOf(TWO_HOURS, HALF_DAY, FULL_DAY)
    val filterOptions = listOf(ALL) + selectable
}

object GenderOptions {
    const val ANY = "Any"
    const val MALE = "Male"
    const val FEMALE = "Female"

    val filterOptions = listOf(ANY, MALE, FEMALE)
    val workerOptions = listOf(MALE, FEMALE)
}

object HubliAreas {
    val suggestions = listOf(
        "Vidyanagar",
        "Keshwapur",
        "Gokul Road",
        "Deshpande Nagar",
        "Unkal Cross",
        "Navanagar",
        "Shirur Park",
        "Old Hubli",
        "Hubli Central"
    )
}

data class WorkFilterState(
    val searchQuery: String = "",
    val selectedSkill: String = SkillKeys.ALL,
    val selectedDuration: String = DurationKeys.ALL,
    val selectedGender: String = GenderOptions.ANY,
    val availableOnly: Boolean = false,
    val maxDailyRate: Int = 1500,
    val sortOption: SortOption = SortOption.NEAREST
)

data class ValidationResult(
    val isValid: Boolean,
    val errorKey: String? = null
)

object ManeKelsaLogic {
    const val MIN_DAILY_RATE = 100
    const val MAX_FILTER_RATE = 1500

    fun isValidPhone(rawPhone: String): Boolean {
        val digits = rawPhone.filter { it.isDigit() }
        return digits.length == 10 || (digits.length == 12 && digits.startsWith("91"))
    }

    fun normalizePhone(rawPhone: String): String {
        val digits = rawPhone.filter { it.isDigit() }
        return if (digits.length == 12 && digits.startsWith("91")) digits.drop(2) else digits
    }

    fun validateWorkerForm(
        name: String,
        phone: String,
        area: String,
        dailyRateText: String
    ): ValidationResult {
        if (name.trim().length < 2) return ValidationResult(false, "error_name")
        if (!isValidPhone(phone)) return ValidationResult(false, "error_phone")
        if (area.trim().isEmpty()) return ValidationResult(false, "error_area")
        val rate = dailyRateText.trim().toIntOrNull()
        if (rate == null || rate < MIN_DAILY_RATE) return ValidationResult(false, "error_rate")
        return ValidationResult(true)
    }

    fun validateJobForm(
        contractorName: String,
        phone: String,
        workType: String,
        area: String,
        rateText: String
    ): ValidationResult {
        if (contractorName.trim().length < 2) return ValidationResult(false, "error_contractor")
        if (!isValidPhone(phone)) return ValidationResult(false, "error_phone")
        if (workType.trim().isEmpty()) return ValidationResult(false, "error_work_type")
        if (area.trim().isEmpty()) return ValidationResult(false, "error_area")
        val rate = rateText.trim().toIntOrNull()
        if (rate == null || rate < 50) return ValidationResult(false, "error_rate")
        return ValidationResult(true)
    }

    fun filterAndSortWorkers(workers: List<Worker>, filter: WorkFilterState): List<Worker> {
        val query = filter.searchQuery.trim()
        val filtered = workers.filter { worker ->
            val matchesSearch = query.isEmpty() ||
                worker.name.contains(query, ignoreCase = true) ||
                worker.area.contains(query, ignoreCase = true) ||
                worker.skillKey.contains(query, ignoreCase = true)
            val matchesSkill = filter.selectedSkill == SkillKeys.ALL ||
                SkillKeys.normalize(worker.skillKey) == filter.selectedSkill
            val matchesDuration = filter.selectedDuration == DurationKeys.ALL ||
                worker.workingHours == filter.selectedDuration ||
                (filter.selectedDuration == DurationKeys.TWO_HOURS && worker.rateTwoHour > 0)
            val matchesGender = filter.selectedGender == GenderOptions.ANY ||
                worker.gender.equals(filter.selectedGender, ignoreCase = true)
            val matchesAvailability = !filter.availableOnly || worker.isAvailable
            val matchesRate = worker.rateDaily <= filter.maxDailyRate

            matchesSearch && matchesSkill && matchesDuration && matchesGender && matchesAvailability && matchesRate
        }

        return when (filter.sortOption) {
            SortOption.NEAREST -> filtered.sortedWith(
                compareByDescending<Worker> { it.isAvailable }.thenBy { it.distanceKm }
            )
            SortOption.LOWEST_RATE -> filtered.sortedWith(
                compareBy<Worker> { it.rateDaily }.thenBy { it.distanceKm }
            )
            SortOption.HIGHEST_RATING -> filtered.sortedWith(
                compareByDescending<Worker> { it.rating }.thenByDescending { it.reviewCount }
            )
        }
    }

    fun filterJobsByStatus(jobs: List<JobPost>, statusFilter: String): List<JobPost> {
        val list = if (statusFilter == "All") {
            jobs
        } else {
            jobs.filter { it.status.equals(statusFilter, ignoreCase = true) }
        }
        return list.sortedByDescending { it.createdAt }
    }

    fun estimateTwoHourRate(dailyRate: Int): Int {
        if (dailyRate <= 0) return 0
        val raw = (dailyRate * 0.35f).toInt()
        return ((raw + 25) / 50) * 50
    }
}
