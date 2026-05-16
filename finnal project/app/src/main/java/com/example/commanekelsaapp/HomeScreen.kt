package com.example.commanekelsaapp

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import android.util.Log

data class Worker(
    val id: String = "",
    val name: String = "",
    val skillResId: Int = 0,
    val category: String = "",
    val area: String = "",
    val rate: Int = 0,
    val isAvailable: Boolean = false,
    val phoneNumber: String = "",
    val rating: String = "",
    val gender: String = "",
    val workingHours: String = ""
)

data class JobPost(
    val id: String = "",
    val contractorName: String = "",
    val workType: String = "",
    val rate: Float = 0f,
    val area: String = "",
    val phone: String = "",
    val workingHours: String = "",
    val genderRequired: String = "Any",
    val status: String = "Open"
)



enum class NavTab(val title: String, val icon: ImageVector) {
    HOME("Home", Icons.Filled.Home),
    JOBS("Jobs Update", Icons.Filled.Work),
    EARNINGS("Earnings", Icons.Filled.AttachMoney),
    PROFILE("Profile", Icons.Filled.Person)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: WorkerViewModel = viewModel()) {
    var selectedTab by remember { mutableStateOf(NavTab.HOME) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    val displayTitle = if (selectedTab == NavTab.HOME) stringResource(id = R.string.app_name) else selectedTab.title
                    Text(displayTitle, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold) 
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.Black,
                contentColor = Color.Yellow
            ) {
                NavTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = { Icon(tab.icon, contentDescription = tab.title, modifier = Modifier.size(28.dp)) },
                        label = { Text(tab.title, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.Black,
                            selectedTextColor = Color.Yellow,
                            indicatorColor = Color.Yellow,
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray
                        )
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            when (selectedTab) {
                NavTab.HOME -> HomeContent(viewModel)
                NavTab.JOBS -> JobUpdatesScreen(viewModel)
                NavTab.EARNINGS -> PlaceholderScreen(title = "Earnings Tracker coming soon!")
                NavTab.PROFILE -> ProfileScreen(viewModel)
            }
        }
    }
}

@Composable
fun ProfileScreen(viewModel: WorkerViewModel) {
    var isContractor by remember { mutableStateOf(false) }
    
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Button(
                onClick = { isContractor = false },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (!isContractor) Color.Yellow else Color.DarkGray,
                    contentColor = if (!isContractor) Color.Black else Color.White
                )
            ) { Text("Labour") }
            Spacer(modifier = Modifier.width(16.dp))
            Button(
                onClick = { isContractor = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isContractor) Color.Yellow else Color.DarkGray,
                    contentColor = if (isContractor) Color.Black else Color.White
                )
            ) { Text("Contractor") }
        }
        Spacer(modifier = Modifier.height(24.dp))
        if (isContractor) {
            ContractorForm(viewModel)
        } else {
            LabourForm(viewModel)
        }
    }
}

@Composable
fun ContractorForm(viewModel: WorkerViewModel) {
    val context = LocalContext.current
    var contractorName by remember { mutableStateOf("") }
    var workType by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var workingHours by remember { mutableStateOf("") }
    var genderRequired by remember { mutableStateOf("Any") }

    Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
        Text("Post a New Job", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        Spacer(modifier = Modifier.height(16.dp))
        
        OutlinedTextField(value = contractorName, onValueChange = { contractorName = it }, label = { Text("Contractor Name") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = workType, onValueChange = { workType = it }, label = { Text("Type of Work") }, modifier = Modifier.fillMaxWidth())
        
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Price") }, modifier = Modifier.weight(1f))
            OutlinedTextField(value = area, onValueChange = { area = it }, label = { Text("Area") }, modifier = Modifier.weight(1f))
        }

        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = workingHours, onValueChange = { workingHours = it }, label = { Text("Working Hours") }, modifier = Modifier.fillMaxWidth())
        
        Spacer(modifier = Modifier.height(16.dp))
        Text("Gender Preference", fontWeight = FontWeight.Bold)
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = genderRequired == "Any", onClick = { genderRequired = "Any" })
            Text("Any")
            Spacer(modifier = Modifier.width(8.dp))
            RadioButton(selected = genderRequired == "Male", onClick = { genderRequired = "Male" })
            Text("Male")
            Spacer(modifier = Modifier.width(8.dp))
            RadioButton(selected = genderRequired == "Female", onClick = { genderRequired = "Female" })
            Text("Female")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                val newJob = JobPost(
                    contractorName = contractorName,
                    workType = workType,
                    rate = price.toFloatOrNull() ?: 0f,
                    area = area,
                    phone = phone,
                    workingHours = workingHours,
                    genderRequired = genderRequired
                )
                viewModel.postJob(newJob)
                android.widget.Toast.makeText(context, "Job Posted!", android.widget.Toast.LENGTH_SHORT).show()
                contractorName = ""; workType = ""; price = ""; area = ""; phone = ""; workingHours = ""; genderRequired = "Any"
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Black, contentColor = Color.Yellow)
        ) {
            Text("POST JOB UPDATE")
        }
    }
}

@Composable
fun LabourForm(viewModel: WorkerViewModel) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Registration Status", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = {
                    val testWorker = Worker(
                        name = "Farman (Tester)",
                        category = "Android Developer",
                        area = "Hubli Central",
                        rate = 1000,
                        isAvailable = true,
                        phoneNumber = "9876543210",
                        rating = "5.0",
                        gender = "Male",
                        workingHours = "Full-time",
                        skillResId = R.string.cleaner
                    )
                    viewModel.addWorker(testWorker)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Yellow, contentColor = Color.Black)
            ) {
                Text("REGISTER MYSELF (TEST)", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun JobUpdatesScreen(viewModel: WorkerViewModel) {
    val jobs by viewModel.jobs.collectAsState()
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(jobs.filter { it.status == "Open" }) { job ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Black, contentColor = Color.Yellow),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Type of Work: ${job.workType}", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Rate: ₹${job.rate}", color = Color.Yellow)
                    Text(text = "Area: ${job.area}", color = Color.Yellow)
                    Text(text = "Hours: ${job.workingHours}", color = Color.Yellow)
                    Text(text = "Gender: ${job.genderRequired}", color = Color.Yellow)
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Button(
                        onClick = {
                            android.widget.Toast.makeText(context, "Job Accepted!", android.widget.Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Yellow, contentColor = Color.Black),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("ACCEPT WORK", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun PlaceholderScreen(title: String) {
    Box(
        modifier = Modifier.fillMaxSize().padding(24.dp), 
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title, 
            fontSize = 32.sp, 
            fontWeight = FontWeight.Bold, 
            color = Color.Yellow,
            lineHeight = 40.sp,
            textAlign = TextAlign.Center
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeContent(viewModel: WorkerViewModel = viewModel()) {
    Log.d("WorkerListScreen", "HomeContent (WorkerListScreen) initialized")
    val workers by viewModel.workers.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "Cleaning", "Gardening")

    // Filter Sheet State
    var showFilterSheet by remember { mutableStateOf(false) }
    var wageRange by remember { mutableStateOf(500f..2000f) }
    var selectedGender by remember { mutableStateOf("All") }
    var selectedTiming by remember { mutableStateOf("All") }

    // Filtering logic combining all constraints
    val filteredWorkers = workers // Bypassed for testing
    /* 
    val filteredWorkers = workers.filter { worker ->
        val matchesSearch = worker.area.contains(searchQuery, ignoreCase = true) || 
                            worker.name.contains(searchQuery, ignoreCase = true)
        val matchesCategory = selectedCategory == "All" || worker.category == selectedCategory
        val matchesWage = worker.rate.toFloat() >= wageRange.start && worker.rate.toFloat() <= wageRange.endInclusive
        val matchesGender = selectedGender == "All" || worker.gender == selectedGender
        val matchesTiming = selectedTiming == "All" || worker.workingHours == selectedTiming
        
        matchesSearch && matchesCategory && matchesWage && matchesGender && matchesTiming
    }
    */

    Column(modifier = Modifier.fillMaxSize()) {
        Button(
            onClick = { Log.d("WorkerListScreen", "Test button clicked from UI!") },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text("Test Logcat")
        }

        // High Contrast Search Bar with Filter Button
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search by area or name...", fontSize = 20.sp, color = Color.DarkGray) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search", tint = Color.Black, modifier = Modifier.size(28.dp)) },
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = Color.Yellow,
                    unfocusedBorderColor = Color.White,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black
                ),
                shape = RoundedCornerShape(12.dp),
                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold)
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            // Filter Button
            IconButton(
                onClick = { showFilterSheet = true },
                modifier = Modifier
                    .size(56.dp)
                    .background(Color.Yellow, RoundedCornerShape(12.dp))
            ) {
                Icon(Icons.Filled.FilterList, contentDescription = "Advanced Filters", tint = Color.Black, modifier = Modifier.size(32.dp))
            }
        }

        // Category Row
        LazyRow(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(categories) { category ->
                val isSelected = selectedCategory == category
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedCategory = category },
                    label = { Text(category, fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color.Yellow,
                        selectedLabelColor = Color.Black,
                        containerColor = Color.White,
                        labelColor = Color.Black
                    ),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.height(48.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Worker List
        if (workers.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color.Yellow)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(filteredWorkers) { worker ->
                    WorkerCard(worker, viewModel)
                }
            }
        }
    }

    // Modal Bottom Sheet for Advanced Filters
    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            containerColor = Color.Black,
            contentColor = Color.Yellow
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
                Text("Filters", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = Color.Yellow)
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Wage Range Slider
                Text("Daily Wage Range: ₹${wageRange.start.toInt()} - ₹${wageRange.endInclusive.toInt()}", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                RangeSlider(
                    value = wageRange,
                    onValueChange = { wageRange = it },
                    valueRange = 500f..2000f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color.Yellow,
                        activeTrackColor = Color.Yellow,
                        inactiveTrackColor = Color.DarkGray
                    ),
                    modifier = Modifier.padding(top = 16.dp)
                )
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Gender Filter
                Text("Gender", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(top = 16.dp)) {
                    listOf("All", "Male", "Female").forEach { gender ->
                        FilterChip(
                            selected = selectedGender == gender,
                            onClick = { selectedGender = gender },
                            label = { Text(gender, fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color.Yellow,
                                selectedLabelColor = Color.Black,
                                containerColor = Color.DarkGray,
                                labelColor = Color.White
                            ),
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Working Hours Filter
                Text("Timing", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(top = 16.dp)) {
                    listOf("All", "Full-time", "Part-time").forEach { timing ->
                        FilterChip(
                            selected = selectedTiming == timing,
                            onClick = { selectedTiming = timing },
                            label = { Text(timing, fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color.Yellow,
                                selectedLabelColor = Color.Black,
                                containerColor = Color.DarkGray,
                                labelColor = Color.White
                            ),
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(48.dp))
                
                // Apply Button
                Button(
                    onClick = { showFilterSheet = false },
                    modifier = Modifier.fillMaxWidth().height(72.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Yellow,
                        contentColor = Color.Black
                    )
                ) {
                    Text("Apply Filters", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                }
                
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Composable
fun WorkerCard(worker: Worker, viewModel: WorkerViewModel = viewModel()) {
    val context = LocalContext.current
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    
    val cardBgColor = Color(0xFFFFFF00) // High-Vis Yellow
    val cardContentColor = Color(0xFF000000) // Black
    
    val statusColor = if (worker.isAvailable) Color(0xFF008000) else Color(0xFFFF0000)
    val statusText = if (worker.isAvailable) stringResource(id = R.string.available) else stringResource(id = R.string.not_available)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBgColor, contentColor = cardContentColor),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Status Badge
            Surface(
                color = statusColor,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth().height(60.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = statusText, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Details Section with Circular Profile Icon
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Circular Profile Icon Setup
                Surface(
                    shape = CircleShape,
                    color = Color.Black,
                    modifier = Modifier.size(72.dp)
                ) {
                    Icon(
                        Icons.Filled.Person, 
                        contentDescription = "Profile Picture", 
                        tint = Color.Yellow, 
                        modifier = Modifier.padding(12.dp).fillMaxSize()
                    )
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = worker.name, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = cardContentColor)
                    // Added Working Hours & Gender metadata to the display for context
                    Text(text = "${worker.gender} • ${worker.workingHours}", fontSize = 20.sp, color = Color.DarkGray, fontWeight = FontWeight.Bold)
                    Text(text = "${stringResource(id = worker.skillResId)} • ${worker.area}", fontSize = 22.sp, color = Color(0xFF333333), fontWeight = FontWeight.SemiBold)
                }
                
                Column {
                    IconButton(onClick = { showEditDialog = true }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = Color.Black)
                    }
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = Color.Red)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            
            // Rating and Daily Rate Row
            Row(
                modifier = Modifier.fillMaxWidth(), 
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Thumbs Up Rating
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.ThumbUp, contentDescription = "Trust Rating", tint = Color.Black, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "${worker.rating}/5.0", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black)
                }
                
                // Rate
                Text(
                    text = stringResource(id = R.string.rate, worker.rate.toString()),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF006400) // Dark Green for money
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Call Button - Inverted high contrast (Black BG, Yellow Text)
            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_DIAL).apply {
                        data = Uri.parse("tel:${worker.phoneNumber}")
                    }
                    context.startActivity(intent)
                },
                modifier = Modifier.fillMaxWidth().height(80.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Black,
                    contentColor = Color.Yellow
                )
            ) {
                Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(40.dp))
                Spacer(modifier = Modifier.width(16.dp))
                Text(text = stringResource(id = R.string.call_now), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
            }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Confirm Delete") },
            text = { Text("Are you sure you want to delete ${worker.name}?") },
            confirmButton = {
                TextButton(onClick = { 
                    viewModel.deleteWorker(worker.id)
                    showDeleteConfirm = false
                }) { Text("Delete", color = Color.Red) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }

    if (showEditDialog) {
        var editRate by remember { mutableStateOf(worker.rate.toString()) }
        var isAvailable by remember { mutableStateOf(worker.isAvailable) }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Worker") },
            text = {
                Column {
                    OutlinedTextField(
                        value = editRate,
                        onValueChange = { editRate = it },
                        label = { Text("Rate") }
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isAvailable, onCheckedChange = { isAvailable = it })
                        Text("Available")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val updatedWorker = worker.copy(
                        rate = editRate.toIntOrNull() ?: worker.rate,
                        isAvailable = isAvailable
                    )
                    viewModel.updateWorker(worker.id, updatedWorker)
                    showEditDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Cancel") }
            }
        )
    }
}
