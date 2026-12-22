package com.manekelsa.app

import com.manekelsa.app.data.model.DurationKeys
import com.manekelsa.app.data.model.GenderOptions
import com.manekelsa.app.data.model.JobPost
import com.manekelsa.app.data.model.ManeKelsaLogic
import com.manekelsa.app.data.model.SkillKeys
import com.manekelsa.app.data.model.SortOption
import com.manekelsa.app.data.model.WorkFilterState
import com.manekelsa.app.data.model.Worker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ManeKelsaLogicTest {

    private val sampleWorkers = listOf(
        Worker(
            id = "1", name = "Sita", skillKey = SkillKeys.CLEANING, area = "Keshwapur",
            rateDaily = 450, rateTwoHour = 180, workingHours = DurationKeys.HALF_DAY,
            gender = GenderOptions.FEMALE, distanceKm = 0.5f, rating = 4.9f, reviewCount = 20,
            phoneNumber = "9876543211", isAvailable = true
        ),
        Worker(
            id = "2", name = "Ramesh", skillKey = SkillKeys.GARDENING, area = "Vidyanagar",
            rateDaily = 550, rateTwoHour = 200, workingHours = DurationKeys.FULL_DAY,
            gender = GenderOptions.MALE, distanceKm = 1.2f, rating = 4.6f, reviewCount = 12,
            phoneNumber = "9876543210", isAvailable = true
        ),
        Worker(
            id = "3", name = "Lakshmi", skillKey = SkillKeys.CLEANING, area = "Deshpande Nagar",
            rateDaily = 400, rateTwoHour = 0, workingHours = DurationKeys.FULL_DAY,
            gender = GenderOptions.FEMALE, distanceKm = 0.2f, rating = 4.8f, reviewCount = 15,
            phoneNumber = "9876543213", isAvailable = false
        ),
        Worker(
            id = "4", name = "Kumar", skillKey = SkillKeys.ELECTRICAL, area = "Unkal Cross",
            rateDaily = 900, rateTwoHour = 350, workingHours = DurationKeys.TWO_HOURS,
            gender = GenderOptions.MALE, distanceKm = 2.0f, rating = 4.9f, reviewCount = 40,
            phoneNumber = "9876543214", isAvailable = true
        )
    )

    @Test
    fun filterByNearestPutsAvailableFirstThenNumericDistance() {
        val result = ManeKelsaLogic.filterAndSortWorkers(sampleWorkers, WorkFilterState())
        assertEquals(listOf("1", "2", "4", "3"), result.map { it.id })
    }

    @Test
    fun filterBySkillAndAvailabilityWorks() {
        val filter = WorkFilterState(selectedSkill = SkillKeys.CLEANING, availableOnly = true)
        val result = ManeKelsaLogic.filterAndSortWorkers(sampleWorkers, filter)
        assertEquals(listOf("1"), result.map { it.id })
    }

    @Test
    fun filterBySearchMatchesAreaAndNameCaseInsensitive() {
        val byArea = ManeKelsaLogic.filterAndSortWorkers(sampleWorkers, WorkFilterState(searchQuery = "vidya"))
        assertEquals(listOf("2"), byArea.map { it.id })

        val byName = ManeKelsaLogic.filterAndSortWorkers(sampleWorkers, WorkFilterState(searchQuery = "KUMAR"))
        assertEquals(listOf("4"), byName.map { it.id })
    }

    @Test
    fun filterByTwoHourDurationIncludesWorkersWithTwoHourRate() {
        val result = ManeKelsaLogic.filterAndSortWorkers(
            sampleWorkers,
            WorkFilterState(selectedDuration = DurationKeys.TWO_HOURS)
        )
        assertEquals(listOf("1", "2", "4"), result.map { it.id })
    }

    @Test
    fun sortByLowestRateOrdersAscending() {
        val result = ManeKelsaLogic.filterAndSortWorkers(
            sampleWorkers,
            WorkFilterState(sortOption = SortOption.LOWEST_RATE)
        )
        assertEquals(listOf("3", "1", "2", "4"), result.map { it.id })
    }

    @Test
    fun sortByHighestRatingUsesReviewCountAsTiebreaker() {
        val result = ManeKelsaLogic.filterAndSortWorkers(
            sampleWorkers,
            WorkFilterState(sortOption = SortOption.HIGHEST_RATING)
        )
        assertEquals(listOf("4", "1", "3", "2"), result.map { it.id })
    }

    @Test
    fun phoneValidationAndNormalization() {
        assertTrue(ManeKelsaLogic.isValidPhone("9876543210"))
        assertTrue(ManeKelsaLogic.isValidPhone("+91 98765 43210"))
        assertFalse(ManeKelsaLogic.isValidPhone("12345"))
        assertEquals("9876543210", ManeKelsaLogic.normalizePhone("+91 98765 43210"))
    }

    @Test
    fun workerAndJobValidationRejectInvalidInputs() {
        assertFalse(ManeKelsaLogic.validateWorkerForm("A", "9876543210", "Vidyanagar", "500").isValid)
        assertFalse(ManeKelsaLogic.validateWorkerForm("Ravi", "999", "Vidyanagar", "500").isValid)
        assertFalse(ManeKelsaLogic.validateWorkerForm("Ravi", "9876543210", "", "500").isValid)
        assertFalse(ManeKelsaLogic.validateWorkerForm("Ravi", "9876543210", "Vidyanagar", "50").isValid)
        assertTrue(ManeKelsaLogic.validateWorkerForm("Ravi", "9876543210", "Vidyanagar", "500").isValid)

        assertFalse(ManeKelsaLogic.validateJobForm("A", "9876543210", "Cleaning", "Keshwapur", "400").isValid)
        assertFalse(ManeKelsaLogic.validateJobForm("Mahesh", "9876543210", "", "Keshwapur", "400").isValid)
        assertTrue(ManeKelsaLogic.validateJobForm("Mahesh", "9876543210", "Cleaning", "Keshwapur", "400").isValid)
    }

    @Test
    fun filterJobsByStatusReturnsNewestFirst() {
        val jobs = listOf(
            JobPost(id = "a", status = JobPost.STATUS_OPEN, createdAt = 100L),
            JobPost(id = "b", status = JobPost.STATUS_OPEN, createdAt = 300L),
            JobPost(id = "c", status = JobPost.STATUS_COMPLETED, createdAt = 200L)
        )
        assertEquals(listOf("b", "a"), ManeKelsaLogic.filterJobsByStatus(jobs, JobPost.STATUS_OPEN).map { it.id })
        assertEquals(listOf("b", "c", "a"), ManeKelsaLogic.filterJobsByStatus(jobs, "All").map { it.id })
    }

    @Test
    fun skillNormalizationMapsLegacyKeys() {
        assertEquals(SkillKeys.CLEANING, SkillKeys.normalize("cleaning_skill"))
        assertEquals(SkillKeys.GARDENING, SkillKeys.normalize("skill_gardener"))
        assertEquals(SkillKeys.ELECTRICAL, SkillKeys.normalize("Electrician"))
    }
}
