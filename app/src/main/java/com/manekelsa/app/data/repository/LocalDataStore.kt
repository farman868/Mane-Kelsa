package com.manekelsa.app.data.repository

import android.content.Context
import com.manekelsa.app.EarningsRecord
import com.manekelsa.app.data.model.JobPost
import com.manekelsa.app.data.model.Worker
import org.json.JSONArray
import org.json.JSONObject

/**
 * Lightweight local JSON persistence backed by SharedPreferences so edits, new workers,
 * job posts, and earnings persist across app restarts even without Firebase configured.
 */
class LocalDataStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val mockRepository = MockRepository()

    fun loadWorkers(): List<Worker> {
        val raw = prefs.getString(KEY_WORKERS, null) ?: return mockRepository.getMockWorkers()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).map { i ->
                val obj = array.getJSONObject(i)
                Worker(
                    id = obj.optString("id"),
                    name = obj.optString("name"),
                    skillKey = obj.optString("skillKey", "cleaning"),
                    area = obj.optString("area"),
                    rateDaily = obj.optInt("rateDaily", 0),
                    rateTwoHour = obj.optInt("rateTwoHour", 0),
                    workingHours = obj.optString("workingHours", "full_day"),
                    gender = obj.optString("gender", "Male"),
                    distanceKm = obj.optDouble("distanceKm", 1.0).toFloat(),
                    rating = obj.optDouble("rating", 4.8).toFloat(),
                    reviewCount = obj.optInt("reviewCount", 0),
                    phoneNumber = obj.optString("phoneNumber"),
                    verified = obj.optBoolean("verified", false),
                    isAvailable = obj.optBoolean("isAvailable", true),
                    updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
                )
            }
        }.getOrElse { mockRepository.getMockWorkers() }
    }

    fun saveWorkers(workers: List<Worker>) {
        val array = JSONArray()
        workers.forEach { w ->
            array.put(
                JSONObject().apply {
                    put("id", w.id)
                    put("name", w.name)
                    put("skillKey", w.skillKey)
                    put("area", w.area)
                    put("rateDaily", w.rateDaily)
                    put("rateTwoHour", w.rateTwoHour)
                    put("workingHours", w.workingHours)
                    put("gender", w.gender)
                    put("distanceKm", w.distanceKm.toDouble())
                    put("rating", w.rating.toDouble())
                    put("reviewCount", w.reviewCount)
                    put("phoneNumber", w.phoneNumber)
                    put("verified", w.verified)
                    put("isAvailable", w.isAvailable)
                    put("updatedAt", w.updatedAt)
                }
            )
        }
        prefs.edit().putString(KEY_WORKERS, array.toString()).apply()
    }

    fun loadJobs(): List<JobPost> {
        val raw = prefs.getString(KEY_JOBS, null) ?: return mockRepository.getMockJobs()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).map { i ->
                val obj = array.getJSONObject(i)
                JobPost(
                    id = obj.optString("id"),
                    contractorName = obj.optString("contractorName"),
                    contractorPhone = obj.optString("contractorPhone"),
                    skillKey = obj.optString("skillKey", "cleaning"),
                    workType = obj.optString("workType"),
                    area = obj.optString("area"),
                    durationKey = obj.optString("durationKey", "full_day"),
                    rate = obj.optInt("rate", 0),
                    genderPreference = obj.optString("genderPreference", "Any"),
                    notes = obj.optString("notes"),
                    status = obj.optString("status", JobPost.STATUS_OPEN),
                    acceptedByWorkerId = obj.optString("acceptedByWorkerId"),
                    acceptedByWorkerName = obj.optString("acceptedByWorkerName"),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                    completedAt = obj.optLong("completedAt", 0L)
                )
            }
        }.getOrElse { mockRepository.getMockJobs() }
    }

    fun saveJobs(jobs: List<JobPost>) {
        val array = JSONArray()
        jobs.forEach { j ->
            array.put(
                JSONObject().apply {
                    put("id", j.id)
                    put("contractorName", j.contractorName)
                    put("contractorPhone", j.contractorPhone)
                    put("skillKey", j.skillKey)
                    put("workType", j.workType)
                    put("area", j.area)
                    put("durationKey", j.durationKey)
                    put("rate", j.rate)
                    put("genderPreference", j.genderPreference)
                    put("notes", j.notes)
                    put("status", j.status)
                    put("acceptedByWorkerId", j.acceptedByWorkerId)
                    put("acceptedByWorkerName", j.acceptedByWorkerName)
                    put("createdAt", j.createdAt)
                    put("completedAt", j.completedAt)
                }
            )
        }
        prefs.edit().putString(KEY_JOBS, array.toString()).apply()
    }

    fun loadEarnings(): List<EarningsRecord> {
        val raw = prefs.getString(KEY_EARNINGS, null) ?: return mockRepository.getMockEarnings()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).map { i ->
                val obj = array.getJSONObject(i)
                EarningsRecord(
                    id = obj.optString("id"),
                    rate = obj.optDouble("rate", 0.0).toFloat(),
                    typeOfWork = obj.optString("typeOfWork"),
                    workingHours = obj.optString("workingHours"),
                    labourId = obj.optString("labourId"),
                    contractorName = obj.optString("contractorName"),
                    area = obj.optString("area"),
                    dateMillis = obj.optLong("dateMillis", System.currentTimeMillis())
                )
            }
        }.getOrElse { mockRepository.getMockEarnings() }
    }

    fun saveEarnings(records: List<EarningsRecord>) {
        val array = JSONArray()
        records.forEach { r ->
            array.put(
                JSONObject().apply {
                    put("id", r.id)
                    put("rate", r.rate.toDouble())
                    put("typeOfWork", r.typeOfWork)
                    put("workingHours", r.workingHours)
                    put("labourId", r.labourId)
                    put("contractorName", r.contractorName)
                    put("area", r.area)
                    put("dateMillis", r.dateMillis)
                }
            )
        }
        prefs.edit().putString(KEY_EARNINGS, array.toString()).apply()
    }

    fun getActiveWorkerId(): String? = prefs.getString(KEY_ACTIVE_WORKER_ID, null)
    fun setActiveWorkerId(id: String) {
        prefs.edit().putString(KEY_ACTIVE_WORKER_ID, id).apply()
    }

    fun resetDemoData() {
        prefs.edit()
            .remove(KEY_WORKERS)
            .remove(KEY_JOBS)
            .remove(KEY_EARNINGS)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "manekelsa_local_store"
        private const val KEY_WORKERS = "workers_json"
        private const val KEY_JOBS = "jobs_json"
        private const val KEY_EARNINGS = "earnings_json"
        private const val KEY_ACTIVE_WORKER_ID = "active_worker_id"
    }
}
