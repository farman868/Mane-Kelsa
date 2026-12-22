package com.manekelsa.app

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.manekelsa.app.data.model.JobPost
import com.manekelsa.app.data.model.Worker
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * Direct Firestore helper used when Firebase (`google-services.json`) is configured.
 * Runtime callers should guard creation with `FirebaseApp.getApps(context).isNotEmpty()`.
 */
class FirebaseManager {
    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }
    private val workersCollection get() = db.collection("workers")
    private val jobsCollection get() = db.collection("jobs")
    private val earningsCollection get() = db.collection("earnings")

    fun getWorkersFlow(): Flow<List<Worker>> = callbackFlow {
        val listener = workersCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val workers = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Worker::class.java)?.copy(id = doc.id)
                }
                trySend(workers)
            }
        }
        awaitClose { listener.remove() }
    }

    fun observeWorkers(
        onUpdate: (List<Worker>) -> Unit,
        onError: (Throwable) -> Unit
    ): ListenerRegistration = workersCollection.addSnapshotListener { snapshot, error ->
        if (error != null) {
            onError(error)
            return@addSnapshotListener
        }
        val workers = snapshot?.documents?.mapNotNull { doc ->
            doc.toObject(Worker::class.java)?.copy(id = doc.id)
        } ?: emptyList()
        onUpdate(workers)
    }

    fun observeJobs(
        onUpdate: (List<JobPost>) -> Unit,
        onError: (Throwable) -> Unit
    ): ListenerRegistration = jobsCollection.addSnapshotListener { snapshot, error ->
        if (error != null) {
            onError(error)
            return@addSnapshotListener
        }
        val jobs = snapshot?.documents?.mapNotNull { doc ->
            doc.toObject(JobPost::class.java)?.copy(id = doc.id)
        } ?: emptyList()
        onUpdate(jobs)
    }

    fun observeEarnings(
        labourId: String? = null,
        contractorName: String? = null,
        onUpdate: (List<EarningsRecord>) -> Unit,
        onError: (Throwable) -> Unit
    ): ListenerRegistration {
        val query = when {
            !labourId.isNullOrBlank() -> earningsCollection.whereEqualTo("labourId", labourId)
            !contractorName.isNullOrBlank() -> earningsCollection.whereEqualTo("contractorName", contractorName)
            else -> earningsCollection
        }
        return query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                onError(error)
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.mapNotNull { doc ->
                doc.toObject(EarningsRecord::class.java)?.copy(id = doc.id)
            } ?: emptyList()
            onUpdate(list)
        }
    }

    fun upsertWorker(worker: Worker) {
        val docRef = if (worker.id.isNotEmpty()) {
            workersCollection.document(worker.id)
        } else {
            workersCollection.document()
        }
        docRef.set(worker.copy(id = docRef.id, updatedAt = System.currentTimeMillis()))
    }

    fun updateAvailability(workerId: String, isAvailable: Boolean) {
        if (workerId.isNotEmpty()) {
            workersCollection.document(workerId)
                .update(mapOf("isAvailable" to isAvailable, "updatedAt" to System.currentTimeMillis()))
        }
    }

    fun incrementThumbsUp(workerId: String, currentRating: Float, currentCount: Int) {
        if (workerId.isNotEmpty()) {
            val newCount = currentCount + 1
            val blended = (((currentRating * currentCount) + 5.0f) / newCount).coerceIn(1.0f, 5.0f)
            workersCollection.document(workerId)
                .update(mapOf("rating" to blended, "reviewCount" to newCount))
        }
    }

    fun deleteWorker(workerId: String) {
        if (workerId.isNotEmpty()) {
            workersCollection.document(workerId).delete()
        }
    }

    fun upsertJob(job: JobPost) {
        val docRef = if (job.id.isNotEmpty()) jobsCollection.document(job.id) else jobsCollection.document()
        docRef.set(job.copy(id = docRef.id))
    }

    fun deleteJob(jobId: String) {
        if (jobId.isNotEmpty()) {
            jobsCollection.document(jobId).delete()
        }
    }

    fun addEarning(record: EarningsRecord) {
        val docRef = if (record.id.isNotEmpty()) {
            earningsCollection.document(record.id)
        } else {
            earningsCollection.document()
        }
        docRef.set(record.copy(id = docRef.id))
    }
}
