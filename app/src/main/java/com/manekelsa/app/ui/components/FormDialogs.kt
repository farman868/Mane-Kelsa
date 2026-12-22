package com.manekelsa.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.manekelsa.app.R
import com.manekelsa.app.data.model.DurationKeys
import com.manekelsa.app.data.model.GenderOptions
import com.manekelsa.app.data.model.HubliAreas
import com.manekelsa.app.data.model.JobPost
import com.manekelsa.app.data.model.ManeKelsaLogic
import com.manekelsa.app.data.model.SkillKeys
import com.manekelsa.app.data.model.Worker
import com.manekelsa.app.ui.theme.AlertRedBright
import com.manekelsa.app.ui.theme.CharcoalSurface
import com.manekelsa.app.ui.theme.OnAmber
import com.manekelsa.app.ui.theme.SignalAmber
import com.manekelsa.app.ui.utils.durationLabel
import com.manekelsa.app.ui.utils.genderLabel
import com.manekelsa.app.ui.utils.skillLabel
import com.manekelsa.app.ui.utils.validationMessage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkerFormDialog(
    initialWorker: Worker? = null,
    onDismiss: () -> Unit,
    onSave: (Worker) -> Unit
) {
    var name by remember { mutableStateOf(initialWorker?.name.orEmpty()) }
    var phone by remember { mutableStateOf(initialWorker?.phoneNumber.orEmpty()) }
    var area by remember { mutableStateOf(initialWorker?.area.orEmpty()) }
    var skillKey by remember { mutableStateOf(initialWorker?.skillKey ?: SkillKeys.CLEANING) }
    var durationKey by remember { mutableStateOf(initialWorker?.workingHours ?: DurationKeys.FULL_DAY) }
    var gender by remember { mutableStateOf(initialWorker?.gender ?: GenderOptions.MALE) }
    var dailyRateText by remember { mutableStateOf(initialWorker?.rateDaily?.takeIf { it > 0 }?.toString().orEmpty()) }
    var twoHourRateText by remember { mutableStateOf(initialWorker?.rateTwoHour?.takeIf { it > 0 }?.toString().orEmpty()) }
    var isAvailable by remember { mutableStateOf(initialWorker?.isAvailable ?: true) }
    var errorKey by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalSurface,
        title = {
            Text(
                text = stringResource(
                    if (initialWorker == null) R.string.register_worker_title else R.string.edit_worker_title
                ),
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorKey = null },
                    label = { Text(stringResource(R.string.worker_name_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it.filter { c -> c.isDigit() || c == '+' }; errorKey = null },
                    label = { Text(stringResource(R.string.phone_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = area,
                    onValueChange = { area = it; errorKey = null },
                    label = { Text(stringResource(R.string.area_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(HubliAreas.suggestions.take(5)) { suggestion ->
                        FilterChip(
                            selected = area.equals(suggestion, ignoreCase = true),
                            onClick = { area = suggestion; errorKey = null },
                            label = { Text(suggestion, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SignalAmber,
                                selectedLabelColor = OnAmber
                            )
                        )
                    }
                }

                Text(stringResource(R.string.skill_category_label), fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(SkillKeys.selectable) { key ->
                        FilterChip(
                            selected = skillKey == key,
                            onClick = { skillKey = key },
                            label = { Text(skillLabel(key)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SignalAmber,
                                selectedLabelColor = OnAmber
                            )
                        )
                    }
                }

                Text(stringResource(R.string.duration_label), fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DurationKeys.selectable.forEach { key ->
                        FilterChip(
                            selected = durationKey == key,
                            onClick = { durationKey = key },
                            label = { Text(durationLabel(key)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SignalAmber,
                                selectedLabelColor = OnAmber
                            )
                        )
                    }
                }

                Text(stringResource(R.string.gender_label), fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GenderOptions.workerOptions.forEach { option ->
                        FilterChip(
                            selected = gender == option,
                            onClick = { gender = option },
                            label = { Text(genderLabel(option)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SignalAmber,
                                selectedLabelColor = OnAmber
                            )
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dailyRateText,
                        onValueChange = { dailyRateText = it.filter(Char::isDigit); errorKey = null },
                        label = { Text(stringResource(R.string.daily_rate_input_label)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = twoHourRateText,
                        onValueChange = { twoHourRateText = it.filter(Char::isDigit) },
                        label = { Text(stringResource(R.string.two_hour_rate_input_label)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = isAvailable,
                        onCheckedChange = { isAvailable = it },
                        colors = CheckboxDefaults.colors(checkedColor = SignalAmber, checkmarkColor = OnAmber)
                    )
                    Text(stringResource(R.string.available))
                }

                if (errorKey != null) {
                    Text(
                        text = validationMessage(errorKey),
                        color = AlertRedBright,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val result = ManeKelsaLogic.validateWorkerForm(name, phone, area, dailyRateText)
                    if (!result.isValid) {
                        errorKey = result.errorKey
                        return@Button
                    }
                    val dailyRate = dailyRateText.toInt()
                    val twoHrRate = twoHourRateText.toIntOrNull() ?: ManeKelsaLogic.estimateTwoHourRate(dailyRate)
                    val worker = (initialWorker ?: Worker()).copy(
                        name = name.trim(),
                        phoneNumber = ManeKelsaLogic.normalizePhone(phone),
                        area = area.trim(),
                        skillKey = skillKey,
                        workingHours = durationKey,
                        gender = gender,
                        rateDaily = dailyRate,
                        rateTwoHour = twoHrRate,
                        distanceKm = initialWorker?.distanceKm ?: 1.0f,
                        isAvailable = isAvailable
                    )
                    onSave(worker)
                },
                colors = ButtonDefaults.buttonColors(containerColor = SignalAmber, contentColor = OnAmber),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(stringResource(R.string.save), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostJobDialog(
    onDismiss: () -> Unit,
    onPost: (JobPost) -> Unit
) {
    var contractorName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var workType by remember { mutableStateOf("") }
    var skillKey by remember { mutableStateOf(SkillKeys.CLEANING) }
    var area by remember { mutableStateOf("") }
    var durationKey by remember { mutableStateOf(DurationKeys.HALF_DAY) }
    var rateText by remember { mutableStateOf("") }
    var genderPref by remember { mutableStateOf(GenderOptions.ANY) }
    var notes by remember { mutableStateOf("") }
    var errorKey by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalSurface,
        title = {
            Text(stringResource(R.string.post_job_title), fontWeight = FontWeight.ExtraBold)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = contractorName,
                    onValueChange = { contractorName = it; errorKey = null },
                    label = { Text(stringResource(R.string.contractor_name_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it.filter { c -> c.isDigit() || c == '+' }; errorKey = null },
                    label = { Text(stringResource(R.string.phone_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = workType,
                    onValueChange = { workType = it; errorKey = null },
                    label = { Text(stringResource(R.string.work_type_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(stringResource(R.string.skill_category_label), fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(SkillKeys.selectable) { key ->
                        FilterChip(
                            selected = skillKey == key,
                            onClick = { skillKey = key },
                            label = { Text(skillLabel(key)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SignalAmber,
                                selectedLabelColor = OnAmber
                            )
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = rateText,
                        onValueChange = { rateText = it.filter(Char::isDigit); errorKey = null },
                        label = { Text(stringResource(R.string.rate_label)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = area,
                        onValueChange = { area = it; errorKey = null },
                        label = { Text(stringResource(R.string.area_label)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Text(stringResource(R.string.duration_label), fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DurationKeys.selectable.forEach { key ->
                        FilterChip(
                            selected = durationKey == key,
                            onClick = { durationKey = key },
                            label = { Text(durationLabel(key)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SignalAmber,
                                selectedLabelColor = OnAmber
                            )
                        )
                    }
                }
                Text(stringResource(R.string.gender_preference), fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GenderOptions.filterOptions.forEach { option ->
                        FilterChip(
                            selected = genderPref == option,
                            onClick = { genderPref = option },
                            label = { Text(genderLabel(option)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SignalAmber,
                                selectedLabelColor = OnAmber
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(stringResource(R.string.notes_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2
                )
                if (errorKey != null) {
                    Text(
                        text = validationMessage(errorKey),
                        color = AlertRedBright,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val result = ManeKelsaLogic.validateJobForm(
                        contractorName = contractorName,
                        phone = phone,
                        workType = workType,
                        area = area,
                        rateText = rateText
                    )
                    if (!result.isValid) {
                        errorKey = result.errorKey
                        return@Button
                    }
                    onPost(
                        JobPost(
                            contractorName = contractorName.trim(),
                            contractorPhone = ManeKelsaLogic.normalizePhone(phone),
                            skillKey = skillKey,
                            workType = workType.trim(),
                            area = area.trim(),
                            durationKey = durationKey,
                            rate = rateText.toInt(),
                            genderPreference = genderPref,
                            notes = notes.trim(),
                            status = JobPost.STATUS_OPEN
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = SignalAmber, contentColor = OnAmber),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(stringResource(R.string.post_job_btn), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEarningDialog(
    onDismiss: () -> Unit,
    onAdd: (typeOfWork: String, rate: Float, workingHours: String, clientName: String, area: String) -> Unit
) {
    var workType by remember { mutableStateOf("") }
    var rateText by remember { mutableStateOf("") }
    var durationKey by remember { mutableStateOf(DurationKeys.HALF_DAY) }
    var clientName by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("") }
    var errorKey by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalSurface,
        title = {
            Text(stringResource(R.string.add_earning_title), fontWeight = FontWeight.ExtraBold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = workType,
                    onValueChange = { workType = it; errorKey = null },
                    label = { Text(stringResource(R.string.work_type_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = rateText,
                    onValueChange = { rateText = it.filter(Char::isDigit); errorKey = null },
                    label = { Text(stringResource(R.string.rate_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(stringResource(R.string.duration_label), fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DurationKeys.selectable.forEach { key ->
                        FilterChip(
                            selected = durationKey == key,
                            onClick = { durationKey = key },
                            label = { Text(durationLabel(key)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SignalAmber,
                                selectedLabelColor = OnAmber
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = clientName,
                    onValueChange = { clientName = it },
                    label = { Text(stringResource(R.string.client_name_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = area,
                    onValueChange = { area = it },
                    label = { Text(stringResource(R.string.area_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorKey != null) {
                    Text(
                        text = validationMessage(errorKey),
                        color = AlertRedBright,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (workType.trim().isEmpty()) {
                        errorKey = "error_work_type"
                        return@Button
                    }
                    val amount = rateText.toFloatOrNull()
                    if (amount == null || amount < 50f) {
                        errorKey = "error_rate"
                        return@Button
                    }
                    val hoursLabel = when (durationKey) {
                        DurationKeys.TWO_HOURS -> "2 Hours"
                        DurationKeys.HALF_DAY -> "Half-Day"
                        else -> "Full-Day"
                    }
                    onAdd(workType, amount, hoursLabel, clientName, area)
                },
                colors = ButtonDefaults.buttonColors(containerColor = SignalAmber, contentColor = OnAmber),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(stringResource(R.string.save), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
