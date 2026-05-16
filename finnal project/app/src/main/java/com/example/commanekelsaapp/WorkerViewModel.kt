package com.example.commanekelsaapp

import android.util.Log
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class WorkerViewModel : ViewModel() {
    private val _workers = MutableStateFlow<List<Worker>>(emptyList())
    val workers: StateFlow<List<Worker>> = _workers.asStateFlow()
    
    private val _jobs = MutableStateFlow<List<JobPost>>(emptyList())
    val jobs: StateFlow<List<JobPost>> = _jobs.asStateFlow()

    private val db = Firebase.firestore

    init {
        fetchWorkersRealtime()
        fetchJobs()
    }

    private fun fetchWorkersRealtime() {
        Log.d("WorkerViewModel", "Connection Started")
        db.collection("workers").addSnapshotListener { snapshot, e ->
            if (e != null) {
                Log.d("WorkerViewModel", "Error", e)
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val workerList = snapshot.documents.mapNotNull { doc -> 
                    doc.toObject(Worker::class.java)?.copy(id = doc.id) 
                }
                _workers.value = workerList
                Log.d("WorkerViewModel", "Success (Count): ${workerList.size}")
            }
        }
    }

    private fun fetchJobs() {
        db.collection("jobs").addSnapshotListener { snapshot, e ->
            if (e != null) {
                Log.d("WorkerViewModel", "Error fetching jobs", e)
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val jobList = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(JobPost::class.java)?.copy(id = doc.id)
                }
                _jobs.value = jobList
            }
        }
    }

    fun toggleAvailability(workerId: String, currentStatus: Boolean) {
        db.collection("workers").document(workerId).update("isAvailable", !currentStatus)
    }

    fun addWorker(worker: Worker) {
        db.collection("workers").add(worker)
            .addOnSuccessListener { Log.d("WorkerViewModel", "Worker added successfully") }
            .addOnFailureListener { e -> Log.d("WorkerViewModel", "Error adding worker", e) }
    }

    fun postJob(job: JobPost) {
        db.collection("jobs").add(job)
            .addOnSuccessListener { Log.d("WorkerViewModel", "Job posted successfully") }
            .addOnFailureListener { e -> Log.d("WorkerViewModel", "Error posting job", e) }
    }

    fun updateWorker(workerId: String, updatedWorker: Worker) {
        db.collection("workers").document(workerId).set(updatedWorker)
            .addOnSuccessListener { Log.d("WorkerViewModel", "Worker updated successfully") }
            .addOnFailureListener { e -> Log.d("WorkerViewModel", "Error updating worker", e) }
    }

    fun deleteWorker(workerId: String) {
        db.collection("workers").document(workerId).delete()
            .addOnSuccessListener { Log.d("WorkerViewModel", "Worker deleted successfully") }
            .addOnFailureListener { e -> Log.d("WorkerViewModel", "Error deleting worker", e) }
    }

    fun deleteJob(jobId: String) {
        db.collection("jobs").document(jobId).delete()
            .addOnSuccessListener { Log.d("WorkerViewModel", "Job deleted successfully") }
            .addOnFailureListener { e -> Log.d("WorkerViewModel", "Error deleting job", e) }
    }
}
