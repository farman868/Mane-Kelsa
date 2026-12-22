package com.manekelsa.app.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.ListenerRegistration
import com.manekelsa.app.EarningsRecord
import com.manekelsa.app.FirebaseManager
import com.manekelsa.app.data.model.DurationKeys
import com.manekelsa.app.data.model.JobPost
import com.manekelsa.app.data.model.ManeKelsaLogic
import com.manekelsa.app.data.model.SortOption
import com.manekelsa.app.data.model.WorkFilterState
import com.manekelsa.app.data.model.Worker
import com.manekelsa.app.data.repository.LocalDataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.util.UUID

class WorkerViewModel(application: Application) : AndroidViewModel(application) {
    private val localStore = LocalDataStore(application)
    private val firebaseEnabled: Boolean = runCatching {
        FirebaseApp.getApps(application).isNotEmpty()
    }.getOrDefault(false)

    private val firebaseManager: FirebaseManager? = if (firebaseEnabled) FirebaseManager() else null

    private var workersListener: ListenerRegistration? = null
    private var jobsListener: ListenerRegistration? = null
    private var earningsListener: ListenerRegistration? = null

    private val _isFirebaseConnected = MutableStateFlow(firebaseEnabled)
    val isFirebaseConnected: StateFlow<Boolean> = _isFirebaseConnected.asStateFlow()

    private val _isLoading = MutableStateFlow(firebaseEnabled)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _workers = MutableStateFlow<List<Worker>>(emptyList())
    val workers: StateFlow<List<Worker>> = _workers.asStateFlow()

    private val _jobs = MutableStateFlow<List<JobPost>>(emptyList())
    val jobs: StateFlow<List<JobPost>> = _jobs.asStateFlow()

    private val _newEarnings = MutableStateFlow<List<EarningsRecord>>(emptyList())
    val newEarnings: StateFlow<List<EarningsRecord>> = _newEarnings.asStateFlow()

    private val _filterState = MutableStateFlow(WorkFilterState())
    val filterState: StateFlow<WorkFilterState> = _filterState.asStateFlow()

    private val _activeWorkerId = MutableStateFlow(localStore.getActiveWorkerId().orEmpty())
    val activeWorkerId: StateFlow<String> = _activeWorkerId.asStateFlow()

    val filteredWorkers: StateFlow<List<Worker>> = combine(_workers, _filterState) { list, filter ->
        ManeKelsaLogic.filterAndSortWorkers(list, filter)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeWorker: StateFlow<Worker?> = combine(_workers, _activeWorkerId) { list, activeId ->
        list.firstOrNull { it.id == activeId } ?: list.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val totalBalance: StateFlow<Float> = _newEarnings.map { list ->
        list.sumOf { it.rate.toDouble() }.toFloat()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0f)

    val todayEarnings: StateFlow<Float> = _newEarnings.map { list ->
        val dayAgo = System.currentTimeMillis() - 86_400_000L
        list.filter { it.dateMillis >= dayAgo }.sumOf { it.rate.toDouble() }.toFloat()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0f)

    val completedJobsCount: StateFlow<Int> = _jobs.map { list ->
        list.count { it.status == JobPost.STATUS_COMPLETED }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    init {
        if (firebaseEnabled && firebaseManager != null) {
            attachFirebaseListeners(firebaseManager)
        } else {
            loadLocalData()
        }
    }

    private fun loadLocalData() {
        val loadedWorkers = localStore.loadWorkers()
        _workers.value = loadedWorkers
        _jobs.value = localStore.loadJobs()
        _newEarnings.value = localStore.loadEarnings()
        if (_activeWorkerId.value.isBlank() && loadedWorkers.isNotEmpty()) {
            val firstId = loadedWorkers.first().id
            _activeWorkerId.value = firstId
            localStore.setActiveWorkerId(firstId)
        }
        _isLoading.value = false
    }

    private fun attachFirebaseListeners(manager: FirebaseManager) {
        workersListener = manager.observeWorkers(
            onUpdate = { list ->
                _workers.value = list
                _isLoading.value = false
                if (_activeWorkerId.value.isBlank() && list.isNotEmpty()) {
                    _activeWorkerId.value = list.first().id
                }
            },
            onError = { e ->
                Log.e("WorkerViewModel", "Error loading workers", e)
                _errorMessage.value = e.localizedMessage
                _isLoading.value = false
            }
        )

        jobsListener = manager.observeJobs(
            onUpdate = { list -> _jobs.value = list },
            onError = { e ->
                Log.e("WorkerViewModel", "Error loading jobs", e)
                _errorMessage.value = e.localizedMessage
            }
        )

        startEarningsListener(role = "admin", userName = "")
    }

    fun startEarningsListener(role: String, userName: String) {
        val manager = firebaseManager ?: return
        earningsListener?.remove()
        earningsListener = manager.observeEarnings(
            labourId = if (role == "worker" && userName.isNotBlank()) userName else null,
            contractorName = if (role != "worker" && userName.isNotBlank()) userName else null,
            onUpdate = { list ->
                _newEarnings.value = list.sortedByDescending { it.dateMillis }
                Log.d("Firebase", "Loaded ${list.size} earning records")
            },
            onError = { e ->
                Log.e("Firebase", "Error fetching earnings: ${e.message}")
                _errorMessage.value = e.localizedMessage
            }
        )
    }

    fun selectActiveWorker(workerId: String) {
        _activeWorkerId.value = workerId
        localStore.setActiveWorkerId(workerId)
    }

    fun toggleAvailability(workerId: String, currentStatus: Boolean) {
        val newStatus = !currentStatus
        val updated = _workers.value.map { worker ->
            if (worker.id == workerId) {
                worker.copy(isAvailable = newStatus, updatedAt = System.currentTimeMillis())
            } else {
                worker
            }
        }
        _workers.value = updated
        if (firebaseManager != null) {
            firebaseManager.updateAvailability(workerId, newStatus)
        } else {
            localStore.saveWorkers(updated)
        }
    }

    fun addWorker(worker: Worker) {
        val id = worker.id.ifBlank { "w_${UUID.randomUUID().toString().take(8)}" }
        val normalized = worker.copy(
            id = id,
            phoneNumber = ManeKelsaLogic.normalizePhone(worker.phoneNumber),
            rateTwoHour = if (worker.rateTwoHour > 0) {
                worker.rateTwoHour
            } else {
                ManeKelsaLogic.estimateTwoHourRate(worker.rateDaily)
            },
            updatedAt = System.currentTimeMillis()
        )
        if (firebaseManager != null) {
            firebaseManager.upsertWorker(normalized)
        } else {
            val updated = listOf(normalized) + _workers.value
            _workers.value = updated
            localStore.saveWorkers(updated)
        }
        selectActiveWorker(normalized.id)
    }

    fun updateWorker(updatedWorker: Worker) {
        val clean = updatedWorker.copy(
            phoneNumber = ManeKelsaLogic.normalizePhone(updatedWorker.phoneNumber),
            updatedAt = System.currentTimeMillis()
        )
        if (firebaseManager != null) {
            firebaseManager.upsertWorker(clean)
        } else {
            val updated = _workers.value.map { if (it.id == clean.id) clean else it }
            _workers.value = updated
            localStore.saveWorkers(updated)
        }
    }

    fun deleteWorker(workerId: String) {
        if (firebaseManager != null) {
            firebaseManager.deleteWorker(workerId)
        } else {
            val updated = _workers.value.filterNot { it.id == workerId }
            _workers.value = updated
            localStore.saveWorkers(updated)
            if (_activeWorkerId.value == workerId) {
                _activeWorkerId.value = updated.firstOrNull()?.id.orEmpty()
            }
        }
    }

    fun giveThumbsUp(workerId: String) {
        val target = _workers.value.firstOrNull { it.id == workerId } ?: return
        val newCount = target.reviewCount + 1
        val newRating = (((target.rating * target.reviewCount) + 5.0f) / newCount).coerceIn(1.0f, 5.0f)
        if (firebaseManager != null) {
            firebaseManager.incrementThumbsUp(workerId, target.rating, target.reviewCount)
        } else {
            val updated = _workers.value.map {
                if (it.id == workerId) it.copy(rating = newRating, reviewCount = newCount) else it
            }
            _workers.value = updated
            localStore.saveWorkers(updated)
        }
    }

    fun postJob(job: JobPost) {
        val id = job.id.ifBlank { "j_${UUID.randomUUID().toString().take(8)}" }
        val clean = job.copy(
            id = id,
            contractorPhone = ManeKelsaLogic.normalizePhone(job.contractorPhone),
            status = JobPost.STATUS_OPEN,
            createdAt = System.currentTimeMillis()
        )
        if (firebaseManager != null) {
            firebaseManager.upsertJob(clean)
        } else {
            val updated = listOf(clean) + _jobs.value
            _jobs.value = updated
            localStore.saveJobs(updated)
        }
    }

    fun acceptJob(jobId: String, worker: Worker) {
        val target = _jobs.value.firstOrNull { it.id == jobId } ?: return
        val updatedJob = target.copy(
            status = JobPost.STATUS_ACCEPTED,
            acceptedByWorkerId = worker.id,
            acceptedByWorkerName = worker.name
        )
        if (firebaseManager != null) {
            firebaseManager.upsertJob(updatedJob)
        } else {
            val updated = _jobs.value.map { if (it.id == jobId) updatedJob else it }
            _jobs.value = updated
            localStore.saveJobs(updated)
        }
    }

    fun completeJob(jobId: String) {
        val target = _jobs.value.firstOrNull { it.id == jobId } ?: return
        if (target.status == JobPost.STATUS_COMPLETED) return

        val now = System.currentTimeMillis()
        val updatedJob = target.copy(
            status = JobPost.STATUS_COMPLETED,
            completedAt = now
        )
        val durationLabel = when (target.durationKey) {
            DurationKeys.TWO_HOURS -> "2 Hours"
            DurationKeys.HALF_DAY -> "Half-Day"
            else -> "Full-Day"
        }
        val earning = EarningsRecord(
            id = "e_${UUID.randomUUID().toString().take(8)}",
            rate = target.rate.toFloat(),
            typeOfWork = target.workType,
            workingHours = durationLabel,
            labourId = target.acceptedByWorkerId.ifBlank { activeWorker.value?.id.orEmpty() },
            contractorName = target.contractorName,
            area = target.area,
            dateMillis = now
        )

        if (firebaseManager != null) {
            firebaseManager.upsertJob(updatedJob)
            firebaseManager.addEarning(earning)
        } else {
            val updatedJobs = _jobs.value.map { if (it.id == jobId) updatedJob else it }
            _jobs.value = updatedJobs
            localStore.saveJobs(updatedJobs)

            val updatedEarnings = listOf(earning) + _newEarnings.value
            _newEarnings.value = updatedEarnings
            localStore.saveEarnings(updatedEarnings)
        }
    }

    fun deleteJob(jobId: String) {
        if (firebaseManager != null) {
            firebaseManager.deleteJob(jobId)
        } else {
            val updated = _jobs.value.filterNot { it.id == jobId }
            _jobs.value = updated
            localStore.saveJobs(updated)
        }
    }

    fun addManualEarning(typeOfWork: String, rate: Float, workingHours: String, contractorName: String, area: String) {
        val record = EarningsRecord(
            id = "e_${UUID.randomUUID().toString().take(8)}",
            rate = rate,
            typeOfWork = typeOfWork.trim(),
            workingHours = workingHours,
            labourId = activeWorker.value?.id.orEmpty(),
            contractorName = contractorName.trim().ifEmpty { "Direct Cash Job" },
            area = area.trim(),
            dateMillis = System.currentTimeMillis()
        )
        if (firebaseManager != null) {
            firebaseManager.addEarning(record)
        } else {
            val updated = listOf(record) + _newEarnings.value
            _newEarnings.value = updated
            localStore.saveEarnings(updated)
        }
    }

    fun updateFilter(transform: (WorkFilterState) -> WorkFilterState) {
        _filterState.value = transform(_filterState.value)
    }

    fun resetFilters() {
        _filterState.value = WorkFilterState()
    }

    fun sortByProximity() {
        _filterState.value = _filterState.value.copy(sortOption = SortOption.NEAREST)
    }

    fun resetDemoData() {
        if (firebaseManager == null) {
            localStore.resetDemoData()
            loadLocalData()
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    override fun onCleared() {
        workersListener?.remove()
        jobsListener?.remove()
        earningsListener?.remove()
        super.onCleared()
    }
}
