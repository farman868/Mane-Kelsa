package com.manekelsa.app.ui.utils

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.manekelsa.app.R
import com.manekelsa.app.data.model.DurationKeys
import com.manekelsa.app.data.model.GenderOptions
import com.manekelsa.app.data.model.JobPost
import com.manekelsa.app.data.model.SkillKeys
import com.manekelsa.app.data.model.SortOption
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun skillLabel(skillKey: String): String = when (SkillKeys.normalize(skillKey)) {
    SkillKeys.ALL -> stringResource(R.string.filter_all)
    SkillKeys.CLEANING -> stringResource(R.string.cleaning_skill)
    SkillKeys.GARDENING -> stringResource(R.string.gardening_skill)
    SkillKeys.PLUMBING -> stringResource(R.string.plumbing_skill)
    SkillKeys.ELECTRICAL -> stringResource(R.string.electrical_skill)
    SkillKeys.PAINTING -> stringResource(R.string.painting_skill)
    SkillKeys.CARPENTRY -> stringResource(R.string.carpentry_skill)
    SkillKeys.MASONRY -> stringResource(R.string.masonry_skill)
    SkillKeys.HELPER -> stringResource(R.string.helper_skill)
    else -> skillKey.replaceFirstChar { it.uppercase() }
}

@Composable
fun durationLabel(durationKey: String): String = when (durationKey) {
    DurationKeys.ALL -> stringResource(R.string.filter_all)
    DurationKeys.TWO_HOURS -> stringResource(R.string.duration_two_hours)
    DurationKeys.HALF_DAY -> stringResource(R.string.duration_half_day)
    DurationKeys.FULL_DAY -> stringResource(R.string.duration_full_day)
    else -> durationKey
}

@Composable
fun genderLabel(gender: String): String = when (gender) {
    GenderOptions.ANY -> stringResource(R.string.gender_any)
    GenderOptions.MALE -> stringResource(R.string.gender_male)
    GenderOptions.FEMALE -> stringResource(R.string.gender_female)
    else -> gender
}

@Composable
fun jobStatusLabel(status: String): String = when (status) {
    JobPost.STATUS_OPEN -> stringResource(R.string.status_open)
    JobPost.STATUS_ACCEPTED -> stringResource(R.string.status_accepted)
    JobPost.STATUS_COMPLETED -> stringResource(R.string.status_completed)
    else -> stringResource(R.string.filter_all)
}

@Composable
fun sortLabel(option: SortOption): String = when (option) {
    SortOption.NEAREST -> stringResource(R.string.sort_nearest)
    SortOption.LOWEST_RATE -> stringResource(R.string.sort_lowest_rate)
    SortOption.HIGHEST_RATING -> stringResource(R.string.sort_highest_rating)
}

@Composable
fun validationMessage(errorKey: String?): String = when (errorKey) {
    "error_name" -> stringResource(R.string.error_name)
    "error_contractor" -> stringResource(R.string.error_contractor)
    "error_phone" -> stringResource(R.string.error_phone)
    "error_area" -> stringResource(R.string.error_area)
    "error_rate" -> stringResource(R.string.error_rate)
    "error_work_type" -> stringResource(R.string.error_work_type)
    else -> ""
}

fun formatShortDate(millis: Long): String {
    if (millis <= 0L) return ""
    return SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(millis))
}

fun formatRupees(amount: Int): String = "₹$amount"
fun formatRupees(amount: Float): String = "₹${amount.toInt()}"
