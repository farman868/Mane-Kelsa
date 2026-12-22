package com.manekelsa.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.manekelsa.app.EarningsRecord
import com.manekelsa.app.R
import com.manekelsa.app.data.model.DurationKeys
import com.manekelsa.app.data.model.GenderOptions
import com.manekelsa.app.data.model.JobPost
import com.manekelsa.app.data.model.ManeKelsaLogic
import com.manekelsa.app.data.model.SkillKeys
import com.manekelsa.app.data.model.SortOption
import com.manekelsa.app.data.model.UserRole
import com.manekelsa.app.data.model.Worker
import com.manekelsa.app.ui.components.AddEarningDialog
import com.manekelsa.app.ui.components.AvailabilityToggle
import com.manekelsa.app.ui.components.PostJobDialog
import com.manekelsa.app.ui.components.WorkerCard
import com.manekelsa.app.ui.components.WorkerFormDialog
import com.manekelsa.app.ui.theme.AlertRedBright
import com.manekelsa.app.ui.theme.CharcoalBackground
import com.manekelsa.app.ui.theme.CharcoalSurface
import com.manekelsa.app.ui.theme.CharcoalSurfaceHigh
import com.manekelsa.app.ui.theme.CrispBorder
import com.manekelsa.app.ui.theme.InfoBlue
import com.manekelsa.app.ui.theme.OnAmber
import com.manekelsa.app.ui.theme.SignalAmber
import com.manekelsa.app.ui.theme.SoftGray
import com.manekelsa.app.ui.theme.SuccessGreenBright
import com.manekelsa.app.ui.utils.IntentUtils
import com.manekelsa.app.ui.utils.durationLabel
import com.manekelsa.app.ui.utils.formatRupees
import com.manekelsa.app.ui.utils.formatShortDate
import com.manekelsa.app.ui.utils.genderLabel
import com.manekelsa.app.ui.utils.jobStatusLabel
import com.manekelsa.app.ui.utils.skillLabel
import com.manekelsa.app.ui.utils.sortLabel
import com.manekelsa.app.viewmodel.WorkerViewModel

enum class NavTab(val labelRes: Int, val icon: ImageVector) {
    DIRECTORY(R.string.tab_directory, Icons.Filled.Groups),
    JOBS(R.string.tab_jobs, Icons.Filled.Work),
    EARNINGS(R.string.tab_earnings, Icons.Filled.AccountBalanceWallet),
    PROFILE(R.string.tab_profile, Icons.Filled.Person)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: WorkerViewModel,
    userRole: UserRole,
    currentLocale: String,
    onLanguageChange: (String) -> Unit,
    onSwitchRole: () -> Unit
) {
    val context = LocalContext.current
    var selectedTab by rememberSaveable { mutableStateOf(NavTab.DIRECTORY) }
    var showPostJobDialog by remember { mutableStateOf(false) }
    var showAddWorkerDialog by remember { mutableStateOf(false) }
    var showAddEarningDialog by remember { mutableStateOf(false) }
    var editingWorker by remember { mutableStateOf<Worker?>(null) }
    var deletingWorker by remember { mutableStateOf<Worker?>(null) }
    var deletingJob by remember { mutableStateOf<JobPost?>(null) }

    val isFirebaseConnected by viewModel.isFirebaseConnected.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    Scaffold(
        containerColor = CharcoalBackground,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (selectedTab == NavTab.DIRECTORY) {
                                stringResource(R.string.home_title)
                            } else {
                                stringResource(selectedTab.labelRes)
                            },
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isFirebaseConnected) Icons.Filled.CloudDone else Icons.Filled.CloudOff,
                                contentDescription = null,
                                tint = if (isFirebaseConnected) SuccessGreenBright else SignalAmber,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(
                                    if (isFirebaseConnected) R.string.mode_firebase else R.string.mode_demo
                                ),
                                fontSize = 11.sp,
                                color = SoftGray
                            )
                        }
                    }
                },
                actions = {
                    TextButton(
                        onClick = { onLanguageChange(if (currentLocale == "en") "kn" else "en") }
                    ) {
                        Text(
                            text = if (currentLocale == "en") "ಕನ್ನಡ" else "EN",
                            color = SignalAmber,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                    }
                    IconButton(onClick = onSwitchRole) {
                        Icon(
                            imageVector = Icons.Filled.SwapHoriz,
                            contentDescription = stringResource(R.string.action_switch_role),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CharcoalSurface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = CharcoalSurface,
                tonalElevation = 0.dp
            ) {
                NavTab.values().forEach { tab ->
                    val isSelected = selectedTab == tab
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { selectedTab = tab },
                        icon = { Icon(tab.icon, contentDescription = stringResource(tab.labelRes)) },
                        label = {
                            Text(
                                text = stringResource(tab.labelRes),
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = OnAmber,
                            selectedTextColor = SignalAmber,
                            indicatorColor = SignalAmber,
                            unselectedIconColor = SoftGray,
                            unselectedTextColor = SoftGray
                        )
                    )
                }
            }
        },
        floatingActionButton = {
            when {
                selectedTab == NavTab.JOBS && userRole == UserRole.ADMIN -> {
                    FloatingActionButton(
                        onClick = { showPostJobDialog = true },
                        containerColor = SignalAmber,
                        contentColor = OnAmber
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.post_job_btn))
                    }
                }
                selectedTab == NavTab.EARNINGS -> {
                    FloatingActionButton(
                        onClick = { showAddEarningDialog = true },
                        containerColor = SignalAmber,
                        contentColor = OnAmber
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.add_earning_btn))
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (errorMessage != null) {
                Surface(
                    color = AlertRedBright.copy(alpha = 0.18f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, AlertRedBright)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = errorMessage.orEmpty(),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        TextButton(onClick = { viewModel.clearError() }) {
                            Text(stringResource(R.string.dismiss), color = SignalAmber)
                        }
                    }
                }
            }

            when (selectedTab) {
                NavTab.DIRECTORY -> DirectoryTab(
                    viewModel = viewModel,
                    userRole = userRole,
                    onEditWorker = { editingWorker = it },
                    onDeleteWorker = { deletingWorker = it }
                )
                NavTab.JOBS -> JobsTab(
                    viewModel = viewModel,
                    userRole = userRole,
                    onPostJobClick = { showPostJobDialog = true },
                    onDeleteJob = { deletingJob = it }
                )
                NavTab.EARNINGS -> EarningsTab(
                    viewModel = viewModel,
                    onAddEntryClick = { showAddEarningDialog = true }
                )
                NavTab.PROFILE -> ProfileTab(
                    viewModel = viewModel,
                    userRole = userRole,
                    onAddWorkerClick = { showAddWorkerDialog = true },
                    onEditWorkerClick = { editingWorker = it },
                    onPostJobClick = { showPostJobDialog = true },
                    onSwitchRole = onSwitchRole
                )
            }
        }
    }

    if (showAddWorkerDialog) {
        WorkerFormDialog(
            initialWorker = null,
            onDismiss = { showAddWorkerDialog = false },
            onSave = { worker ->
                viewModel.addWorker(worker)
                showAddWorkerDialog = false
                Toast.makeText(context, context.getString(R.string.worker_saved_toast), Toast.LENGTH_SHORT).show()
            }
        )
    }

    editingWorker?.let { target ->
        WorkerFormDialog(
            initialWorker = target,
            onDismiss = { editingWorker = null },
            onSave = { updated ->
                viewModel.updateWorker(updated)
                editingWorker = null
                Toast.makeText(context, context.getString(R.string.worker_saved_toast), Toast.LENGTH_SHORT).show()
            }
        )
    }

    deletingWorker?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingWorker = null },
            containerColor = CharcoalSurface,
            title = { Text(stringResource(R.string.delete), fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(R.string.confirm_delete_worker_fmt, target.name)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteWorker(target.id)
                    deletingWorker = null
                }) {
                    Text(stringResource(R.string.delete), color = AlertRedBright, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingWorker = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (showPostJobDialog) {
        PostJobDialog(
            onDismiss = { showPostJobDialog = false },
            onPost = { job ->
                viewModel.postJob(job)
                showPostJobDialog = false
                Toast.makeText(context, context.getString(R.string.job_posted_toast), Toast.LENGTH_SHORT).show()
            }
        )
    }

    deletingJob?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingJob = null },
            containerColor = CharcoalSurface,
            title = { Text(stringResource(R.string.delete), fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(R.string.confirm_delete_job)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteJob(target.id)
                    deletingJob = null
                }) {
                    Text(stringResource(R.string.delete), color = AlertRedBright, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingJob = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (showAddEarningDialog) {
        AddEarningDialog(
            onDismiss = { showAddEarningDialog = false },
            onAdd = { workType, rate, hours, client, area ->
                viewModel.addManualEarning(workType, rate, hours, client, area)
                showAddEarningDialog = false
                Toast.makeText(context, context.getString(R.string.earning_saved_toast), Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DirectoryTab(
    viewModel: WorkerViewModel,
    userRole: UserRole,
    onEditWorker: (Worker) -> Unit,
    onDeleteWorker: (Worker) -> Unit
) {
    val context = LocalContext.current
    val allWorkers by viewModel.workers.collectAsState()
    val filteredWorkers by viewModel.filteredWorkers.collectAsState()
    val filter by viewModel.filterState.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val activeWorkerId by viewModel.activeWorkerId.collectAsState()

    var showFilterSheet by remember { mutableStateOf(false) }

    val availableCount = allWorkers.count { it.isAvailable }
    val activeFilterCount = listOf(
        filter.selectedDuration != DurationKeys.ALL,
        filter.selectedGender != GenderOptions.ANY,
        filter.availableOnly,
        filter.maxDailyRate < ManeKelsaLogic.MAX_FILTER_RATE,
        filter.sortOption != SortOption.NEAREST
    ).count { it }

    Column(modifier = Modifier.fillMaxSize()) {
        // Search + Filter Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = filter.searchQuery,
                onValueChange = { q -> viewModel.updateFilter { it.copy(searchQuery = q) } },
                placeholder = {
                    Text(
                        text = stringResource(R.string.search_hint),
                        color = SoftGray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = SignalAmber) },
                trailingIcon = {
                    if (filter.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.updateFilter { it.copy(searchQuery = "") } }) {
                            Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.close), tint = SoftGray)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CharcoalSurface,
                    unfocusedContainerColor = CharcoalSurface,
                    focusedBorderColor = SignalAmber,
                    unfocusedBorderColor = CrispBorder,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (activeFilterCount > 0) SignalAmber else CharcoalSurface,
                border = BorderStroke(1.dp, if (activeFilterCount > 0) SignalAmber else CrispBorder),
                onClick = { showFilterSheet = true },
                modifier = Modifier.size(54.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.FilterList,
                        contentDescription = stringResource(R.string.filters_title),
                        tint = if (activeFilterCount > 0) OnAmber else SignalAmber
                    )
                }
            }
        }

        // Skill Category Chips
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(SkillKeys.filterOptions) { skillKey ->
                val selected = filter.selectedSkill == skillKey
                FilterChip(
                    selected = selected,
                    onClick = { viewModel.updateFilter { it.copy(selectedSkill = skillKey) } },
                    label = {
                        Text(
                            text = skillLabel(skillKey),
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SignalAmber,
                        selectedLabelColor = OnAmber,
                        containerColor = CharcoalSurface,
                        labelColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
        }

        // Summary Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.available_count_fmt, availableCount, allWorkers.size),
                style = MaterialTheme.typography.bodyMedium,
                color = SuccessGreenBright,
                fontWeight = FontWeight.Bold
            )
            if (activeFilterCount > 0 || filter.selectedSkill != SkillKeys.ALL || filter.searchQuery.isNotEmpty()) {
                TextButton(onClick = { viewModel.resetFilters() }) {
                    Text(stringResource(R.string.reset_filters), color = SignalAmber, fontWeight = FontWeight.Bold)
                }
            }
        }

        when {
            isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = SignalAmber)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(stringResource(R.string.loading_workers), color = SoftGray)
                    }
                }
            }
            filteredWorkers.isEmpty() -> {
                EmptyStateView(
                    icon = Icons.Filled.Groups,
                    title = stringResource(R.string.no_workers_title),
                    subtitle = stringResource(R.string.no_workers_subtitle),
                    actionLabel = stringResource(R.string.reset_filters),
                    onAction = { viewModel.resetFilters() }
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(filteredWorkers, key = { it.id }) { worker ->
                        val isAdmin = userRole == UserRole.ADMIN
                        val isSelf = worker.id == activeWorkerId
                        WorkerCard(
                            worker = worker,
                            canManage = isAdmin,
                            canToggleStatus = isAdmin || isSelf,
                            onToggleAvailability = { current ->
                                viewModel.toggleAvailability(worker.id, current)
                            },
                            onThumbsUp = {
                                viewModel.giveThumbsUp(worker.id)
                                Toast.makeText(
                                    context,
                                    context.getString(R.string.thanks_rating_toast),
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            onEdit = { onEditWorker(worker) },
                            onDelete = { onDeleteWorker(worker) }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }

    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            containerColor = CharcoalSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.filters_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = SignalAmber
                    )
                    TextButton(onClick = { viewModel.resetFilters() }) {
                        Text(stringResource(R.string.reset_filters), color = SoftGray)
                    }
                }

                // Sort
                Text(stringResource(R.string.sort_by), fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SortOption.values().forEach { option ->
                        FilterChip(
                            selected = filter.sortOption == option,
                            onClick = { viewModel.updateFilter { it.copy(sortOption = option) } },
                            label = { Text(sortLabel(option), maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SignalAmber,
                                selectedLabelColor = OnAmber
                            )
                        )
                    }
                }

                // Max Rate Slider
                Text(
                    text = stringResource(R.string.max_rate_fmt, filter.maxDailyRate),
                    fontWeight = FontWeight.Bold
                )
                Slider(
                    value = filter.maxDailyRate.toFloat(),
                    onValueChange = { v -> viewModel.updateFilter { it.copy(maxDailyRate = (v.toInt() / 50) * 50) } },
                    valueRange = 300f..ManeKelsaLogic.MAX_FILTER_RATE.toFloat(),
                    colors = SliderDefaults.colors(
                        thumbColor = SignalAmber,
                        activeTrackColor = SignalAmber,
                        inactiveTrackColor = CharcoalSurfaceHigh
                    )
                )

                // Duration
                Text(stringResource(R.string.duration_label), fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DurationKeys.filterOptions) { key ->
                        FilterChip(
                            selected = filter.selectedDuration == key,
                            onClick = { viewModel.updateFilter { it.copy(selectedDuration = key) } },
                            label = { Text(durationLabel(key)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SignalAmber,
                                selectedLabelColor = OnAmber
                            )
                        )
                    }
                }

                // Gender
                Text(stringResource(R.string.gender_label), fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GenderOptions.filterOptions.forEach { option ->
                        FilterChip(
                            selected = filter.selectedGender == option,
                            onClick = { viewModel.updateFilter { it.copy(selectedGender = option) } },
                            label = { Text(genderLabel(option)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SignalAmber,
                                selectedLabelColor = OnAmber
                            )
                        )
                    }
                }

                // Available Only
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.available_only), fontWeight = FontWeight.Bold)
                    Switch(
                        checked = filter.availableOnly,
                        onCheckedChange = { checked -> viewModel.updateFilter { it.copy(availableOnly = checked) } },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = OnAmber,
                            checkedTrackColor = SignalAmber
                        )
                    )
                }

                Button(
                    onClick = { showFilterSheet = false },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SignalAmber, contentColor = OnAmber)
                ) {
                    Text(stringResource(R.string.apply_filters), fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun JobsTab(
    viewModel: WorkerViewModel,
    userRole: UserRole,
    onPostJobClick: () -> Unit,
    onDeleteJob: (JobPost) -> Unit
) {
    val context = LocalContext.current
    val allJobs by viewModel.jobs.collectAsState()
    val activeWorker by viewModel.activeWorker.collectAsState()
    var statusFilter by remember { mutableStateOf(JobPost.STATUS_OPEN) }

    val statusOptions = listOf(
        JobPost.STATUS_OPEN,
        JobPost.STATUS_ACCEPTED,
        JobPost.STATUS_COMPLETED,
        "All"
    )
    val filteredJobs = remember(allJobs, statusFilter) {
        ManeKelsaLogic.filterJobsByStatus(allJobs, statusFilter)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(statusOptions) { status ->
                val count = if (status == "All") allJobs.size else allJobs.count { it.status == status }
                FilterChip(
                    selected = statusFilter == status,
                    onClick = { statusFilter = status },
                    label = { Text("${jobStatusLabel(status)} ($count)", fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SignalAmber,
                        selectedLabelColor = OnAmber,
                        containerColor = CharcoalSurface,
                        labelColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
        }

        if (filteredJobs.isEmpty()) {
            EmptyStateView(
                icon = Icons.Filled.Work,
                title = stringResource(R.string.no_jobs_title),
                subtitle = stringResource(R.string.no_jobs_subtitle),
                actionLabel = if (userRole == UserRole.ADMIN) stringResource(R.string.post_job_btn) else null,
                onAction = if (userRole == UserRole.ADMIN) onPostJobClick else null
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(filteredJobs, key = { it.id }) { job ->
                    JobCard(
                        job = job,
                        userRole = userRole,
                        onCall = { IntentUtils.dialPhoneNumber(context, job.contractorPhone) },
                        onAccept = {
                            val worker = activeWorker
                            if (worker != null) {
                                viewModel.acceptJob(job.id, worker)
                                Toast.makeText(
                                    context,
                                    context.getString(R.string.job_accepted_toast),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        onComplete = {
                            viewModel.completeJob(job.id)
                            Toast.makeText(
                                context,
                                context.getString(R.string.job_completed_toast),
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        onDelete = { onDeleteJob(job) }
                    )
                }
            }
        }
    }
}

@Composable
private fun JobCard(
    job: JobPost,
    userRole: UserRole,
    onCall: () -> Unit,
    onAccept: () -> Unit,
    onComplete: () -> Unit,
    onDelete: () -> Unit
) {
    val badgeColor = when (job.status) {
        JobPost.STATUS_OPEN -> SuccessGreenBright
        JobPost.STATUS_ACCEPTED -> InfoBlue
        else -> SoftGray
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
        border = BorderStroke(1.dp, CrispBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = badgeColor.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(50.dp),
                        border = BorderStroke(1.dp, badgeColor)
                    ) {
                        Text(
                            text = jobStatusLabel(job.status),
                            color = badgeColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Surface(
                        color = CharcoalSurfaceHigh,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = skillLabel(job.skillKey),
                            color = SignalAmber,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
                if (userRole == UserRole.ADMIN) {
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = stringResource(R.string.delete),
                            tint = AlertRedBright,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = job.workType,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.posted_by_fmt, job.contractorName),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SoftGray
                    )
                }
                Text(
                    text = formatRupees(job.rate),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = SuccessGreenBright
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = SoftGray, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(job.area, style = MaterialTheme.typography.bodyMedium, color = SoftGray)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Schedule, contentDescription = null, tint = SoftGray, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(durationLabel(job.durationKey), style = MaterialTheme.typography.bodyMedium, color = SoftGray)
                }
                Text(
                    text = genderLabel(job.genderPreference),
                    style = MaterialTheme.typography.bodyMedium,
                    color = SoftGray
                )
            }

            if (job.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = job.notes,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (job.acceptedByWorkerName.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = InfoBlue.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.accepted_by_fmt, job.acceptedByWorkerName),
                        color = InfoBlue,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = onCall,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CrispBorder),
                    modifier = Modifier.height(46.dp)
                ) {
                    Icon(Icons.Filled.Call, contentDescription = null, tint = SignalAmber, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.call_now_button), color = MaterialTheme.colorScheme.onSurface)
                }

                when (job.status) {
                    JobPost.STATUS_OPEN -> {
                        if (userRole == UserRole.WORKER) {
                            Button(
                                onClick = onAccept,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SignalAmber, contentColor = OnAmber),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                            ) {
                                Text(stringResource(R.string.accept_work), fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                    JobPost.STATUS_ACCEPTED -> {
                        Button(
                            onClick = onComplete,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SuccessGreenBright,
                                contentColor = CharcoalBackground
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.mark_complete), fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EarningsTab(
    viewModel: WorkerViewModel,
    onAddEntryClick: () -> Unit
) {
    val earnings by viewModel.newEarnings.collectAsState()
    val total by viewModel.totalBalance.collectAsState()
    val today by viewModel.todayEarnings.collectAsState()
    val completedJobs by viewModel.completedJobsCount.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatCard(
                label = stringResource(R.string.earnings_total),
                value = formatRupees(total),
                accent = SignalAmber,
                modifier = Modifier.weight(1.2f)
            )
            StatCard(
                label = stringResource(R.string.earnings_today),
                value = formatRupees(today),
                accent = SuccessGreenBright,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                label = stringResource(R.string.earnings_jobs_done),
                value = completedJobs.toString(),
                accent = InfoBlue,
                modifier = Modifier.weight(0.9f)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.earnings_history),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            TextButton(onClick = onAddEntryClick) {
                Icon(Icons.Filled.Add, contentDescription = null, tint = SignalAmber, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(stringResource(R.string.add_earning_btn), color = SignalAmber, fontWeight = FontWeight.Bold)
            }
        }

        if (earnings.isEmpty()) {
            EmptyStateView(
                icon = Icons.Filled.AccountBalanceWallet,
                title = stringResource(R.string.no_earnings_title),
                subtitle = stringResource(R.string.no_earnings_subtitle),
                actionLabel = stringResource(R.string.add_earning_btn),
                onAction = onAddEntryClick
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(earnings, key = { it.id.ifBlank { "${it.typeOfWork}_${it.dateMillis}" } }) { record ->
                    EarningRow(record)
                }
            }
        }
    }
}

@Composable
private fun EarningRow(record: EarningsRecord) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
        border = BorderStroke(1.dp, CrispBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(SuccessGreenBright.copy(alpha = 0.16f))
            ) {
                Icon(
                    imageVector = Icons.Filled.AccountBalanceWallet,
                    contentDescription = null,
                    tint = SuccessGreenBright,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = record.typeOfWork.ifBlank { "Daily Work" },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val meta = listOfNotNull(
                    record.workingHours.takeIf { it.isNotBlank() },
                    record.contractorName.takeIf { it.isNotBlank() },
                    record.area.takeIf { it.isNotBlank() }
                ).joinToString(" • ")
                if (meta.isNotEmpty()) {
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SoftGray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                val dateStr = formatShortDate(record.dateMillis)
                if (dateStr.isNotEmpty()) {
                    Text(dateStr, style = MaterialTheme.typography.labelMedium, color = SoftGray.copy(alpha = 0.8f))
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "+${formatRupees(record.rate)}",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = SuccessGreenBright
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileTab(
    viewModel: WorkerViewModel,
    userRole: UserRole,
    onAddWorkerClick: () -> Unit,
    onEditWorkerClick: (Worker) -> Unit,
    onPostJobClick: () -> Unit,
    onSwitchRole: () -> Unit
) {
    val context = LocalContext.current
    val workers by viewModel.workers.collectAsState()
    val jobs by viewModel.jobs.collectAsState()
    val totalPayouts by viewModel.totalBalance.collectAsState()
    val activeWorker by viewModel.activeWorker.collectAsState()
    val isFirebaseConnected by viewModel.isFirebaseConnected.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (userRole == UserRole.WORKER) {
            Text(
                text = stringResource(R.string.my_worker_profile),
                style = MaterialTheme.typography.titleLarge,
                color = SignalAmber
            )

            // Worker switcher chips for testing/demo
            if (workers.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.select_worker_account),
                    style = MaterialTheme.typography.bodyMedium,
                    color = SoftGray
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(workers, key = { it.id }) { worker ->
                        FilterChip(
                            selected = activeWorker?.id == worker.id,
                            onClick = { viewModel.selectActiveWorker(worker.id) },
                            label = { Text(worker.name, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SignalAmber,
                                selectedLabelColor = OnAmber,
                                containerColor = CharcoalSurface
                            )
                        )
                    }
                }
            }

            activeWorker?.let { worker ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                    border = BorderStroke(1.dp, CrispBorder)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = worker.name,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${skillLabel(worker.skillKey)} • ${worker.area} • ${stringResource(R.string.daily_rate_fmt, worker.rateDaily)}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = SignalAmber
                        )
                        Text(
                            text = stringResource(R.string.availability_prompt),
                            style = MaterialTheme.typography.bodyMedium,
                            color = SoftGray
                        )
                        AvailabilityToggle(
                            isAvailable = worker.isAvailable,
                            interactive = true,
                            compact = false,
                            onToggle = { current -> viewModel.toggleAvailability(worker.id, current) }
                        )
                        OutlinedButton(
                            onClick = { onEditWorkerClick(worker) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(stringResource(R.string.edit_worker_title), color = SignalAmber, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Button(
                onClick = onAddWorkerClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SignalAmber, contentColor = OnAmber)
            ) {
                Icon(Icons.Filled.PersonAdd, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.register_worker_title), fontWeight = FontWeight.ExtraBold)
            }
        } else {
            Text(
                text = stringResource(R.string.admin_dashboard_title),
                style = MaterialTheme.typography.titleLarge,
                color = SignalAmber
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatCard(
                    label = stringResource(R.string.stat_total_workers),
                    value = workers.size.toString(),
                    accent = SignalAmber,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = stringResource(R.string.stat_available),
                    value = workers.count { it.isAvailable }.toString(),
                    accent = SuccessGreenBright,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatCard(
                    label = stringResource(R.string.stat_open_jobs),
                    value = jobs.count { it.status == JobPost.STATUS_OPEN }.toString(),
                    accent = InfoBlue,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = stringResource(R.string.stat_payouts),
                    value = formatRupees(totalPayouts),
                    accent = SuccessGreenBright,
                    modifier = Modifier.weight(1f)
                )
            }

            Text(stringResource(R.string.quick_actions), style = MaterialTheme.typography.titleMedium)

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = onAddWorkerClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SignalAmber, contentColor = OnAmber)
                ) {
                    Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.add_worker_btn), fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onPostJobClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CharcoalSurfaceHigh, contentColor = SignalAmber)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.post_job_btn), fontWeight = FontWeight.Bold)
                }
            }
        }

        Divider(color = CrispBorder)

        // Sync Mode Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
            border = BorderStroke(1.dp, CrispBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isFirebaseConnected) Icons.Filled.CloudDone else Icons.Filled.CloudOff,
                        contentDescription = null,
                        tint = if (isFirebaseConnected) SuccessGreenBright else SignalAmber
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(if (isFirebaseConnected) R.string.mode_firebase else R.string.mode_demo),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Text(
                    text = stringResource(
                        if (isFirebaseConnected) R.string.mode_firebase_desc else R.string.mode_demo_desc
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = SoftGray
                )
                if (!isFirebaseConnected) {
                    TextButton(
                        onClick = {
                            viewModel.resetDemoData()
                            Toast.makeText(
                                context,
                                context.getString(R.string.demo_data_reset),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, tint = SignalAmber, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.reset_demo_data), color = SignalAmber, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        OutlinedButton(
            onClick = onSwitchRole,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, CrispBorder)
        ) {
            Icon(Icons.Filled.SwapHoriz, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.action_switch_role),
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
        border = BorderStroke(1.dp, CrispBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = SoftGray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = accent,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun EmptyStateView(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = SignalAmber.copy(alpha = 0.65f),
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = SoftGray,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = onAction,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SignalAmber, contentColor = OnAmber)
                ) {
                    Text(actionLabel, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
