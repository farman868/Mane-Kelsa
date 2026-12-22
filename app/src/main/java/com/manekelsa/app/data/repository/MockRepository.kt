package com.manekelsa.app.data.repository

import com.manekelsa.app.EarningsRecord
import com.manekelsa.app.data.model.DurationKeys
import com.manekelsa.app.data.model.JobPost
import com.manekelsa.app.data.model.SkillKeys
import com.manekelsa.app.data.model.Worker

class MockRepository {
    private val now = System.currentTimeMillis()
    private val hourMs = 3_600_000L
    private val dayMs = 86_400_000L

    fun getMockWorkers(): List<Worker> = listOf(
        Worker(
            id = "w1",
            name = "Ramesh Naik",
            skillKey = SkillKeys.GARDENING,
            area = "Vidyanagar",
            rateDaily = 550,
            rateTwoHour = 200,
            workingHours = DurationKeys.FULL_DAY,
            gender = "Male",
            distanceKm = 0.7f,
            rating = 4.8f,
            reviewCount = 24,
            phoneNumber = "9876543210",
            verified = true,
            isAvailable = true,
            updatedAt = now - hourMs
        ),
        Worker(
            id = "w2",
            name = "Sita Devi",
            skillKey = SkillKeys.CLEANING,
            area = "Keshwapur",
            rateDaily = 450,
            rateTwoHour = 180,
            workingHours = DurationKeys.HALF_DAY,
            gender = "Female",
            distanceKm = 0.5f,
            rating = 4.9f,
            reviewCount = 38,
            phoneNumber = "9876543211",
            verified = true,
            isAvailable = true,
            updatedAt = now - 2 * hourMs
        ),
        Worker(
            id = "w3",
            name = "Manjunath Patil",
            skillKey = SkillKeys.PLUMBING,
            area = "Gokul Road",
            rateDaily = 700,
            rateTwoHour = 300,
            workingHours = DurationKeys.TWO_HOURS,
            gender = "Male",
            distanceKm = 1.4f,
            rating = 4.7f,
            reviewCount = 19,
            phoneNumber = "9876543212",
            verified = true,
            isAvailable = true,
            updatedAt = now - 3 * hourMs
        ),
        Worker(
            id = "w4",
            name = "Lakshmi Kulkarni",
            skillKey = SkillKeys.CLEANING,
            area = "Deshpande Nagar",
            rateDaily = 400,
            rateTwoHour = 150,
            workingHours = DurationKeys.TWO_HOURS,
            gender = "Female",
            distanceKm = 0.9f,
            rating = 4.6f,
            reviewCount = 15,
            phoneNumber = "9876543213",
            verified = false,
            isAvailable = false,
            updatedAt = now - 4 * hourMs
        ),
        Worker(
            id = "w5",
            name = "Kumar Gowda",
            skillKey = SkillKeys.ELECTRICAL,
            area = "Unkal Cross",
            rateDaily = 800,
            rateTwoHour = 350,
            workingHours = DurationKeys.FULL_DAY,
            gender = "Male",
            distanceKm = 2.1f,
            rating = 4.9f,
            reviewCount = 41,
            phoneNumber = "9876543214",
            verified = true,
            isAvailable = true,
            updatedAt = now - 5 * hourMs
        ),
        Worker(
            id = "w6",
            name = "Basavaraj Hosmani",
            skillKey = SkillKeys.PAINTING,
            area = "Navanagar",
            rateDaily = 750,
            rateTwoHour = 0,
            workingHours = DurationKeys.FULL_DAY,
            gender = "Male",
            distanceKm = 2.8f,
            rating = 4.5f,
            reviewCount = 11,
            phoneNumber = "9876543215",
            verified = true,
            isAvailable = false,
            updatedAt = now - dayMs
        ),
        Worker(
            id = "w7",
            name = "Kavita Desai",
            skillKey = SkillKeys.HELPER,
            area = "Shirur Park",
            rateDaily = 380,
            rateTwoHour = 150,
            workingHours = DurationKeys.HALF_DAY,
            gender = "Female",
            distanceKm = 1.1f,
            rating = 4.8f,
            reviewCount = 22,
            phoneNumber = "9876543216",
            verified = true,
            isAvailable = true,
            updatedAt = now - 2 * hourMs
        ),
        Worker(
            id = "w8",
            name = "Salman Khan",
            skillKey = SkillKeys.CARPENTRY,
            area = "Old Hubli",
            rateDaily = 850,
            rateTwoHour = 350,
            workingHours = DurationKeys.FULL_DAY,
            gender = "Male",
            distanceKm = 3.2f,
            rating = 4.7f,
            reviewCount = 17,
            phoneNumber = "9876543217",
            verified = true,
            isAvailable = true,
            updatedAt = now - 6 * hourMs
        )
    )

    fun getMockJobs(): List<JobPost> = listOf(
        JobPost(
            id = "j1",
            contractorName = "Mahesh Joshi",
            contractorPhone = "9845011223",
            skillKey = SkillKeys.CLEANING,
            workType = "Deep Home Cleaning (2 BHK)",
            area = "Vidyanagar",
            durationKey = DurationKeys.HALF_DAY,
            rate = 450,
            genderPreference = "Female",
            notes = "Bring basic dusting cloths. Mop & bucket available at home.",
            status = JobPost.STATUS_OPEN,
            createdAt = now - 2 * hourMs
        ),
        JobPost(
            id = "j2",
            contractorName = "Suresh Shetty",
            contractorPhone = "9845022334",
            skillKey = SkillKeys.GARDENING,
            workType = "Lawn Trimming & Plant Shifting",
            area = "Keshwapur",
            durationKey = DurationKeys.TWO_HOURS,
            rate = 250,
            genderPreference = "Any",
            notes = "Small front garden, tools provided on site.",
            status = JobPost.STATUS_OPEN,
            createdAt = now - 4 * hourMs
        ),
        JobPost(
            id = "j3",
            contractorName = "Anand Kulkarni",
            contractorPhone = "9845033445",
            skillKey = SkillKeys.PLUMBING,
            workType = "Kitchen Sink Leak Fix",
            area = "Gokul Road",
            durationKey = DurationKeys.TWO_HOURS,
            rate = 350,
            genderPreference = "Male",
            notes = "Need quick evening repair after 5 PM.",
            status = JobPost.STATUS_ACCEPTED,
            acceptedByWorkerId = "w3",
            acceptedByWorkerName = "Manjunath Patil",
            createdAt = now - 8 * hourMs
        ),
        JobPost(
            id = "j4",
            contractorName = "Prakash Rao",
            contractorPhone = "9845044556",
            skillKey = SkillKeys.ELECTRICAL,
            workType = "Fan & LED Tube Installation",
            area = "Deshpande Nagar",
            durationKey = DurationKeys.HALF_DAY,
            rate = 600,
            genderPreference = "Male",
            notes = "2 ceiling fans and 3 tube lights.",
            status = JobPost.STATUS_COMPLETED,
            acceptedByWorkerId = "w5",
            acceptedByWorkerName = "Kumar Gowda",
            createdAt = now - 2 * dayMs,
            completedAt = now - dayMs
        )
    )

    fun getMockEarnings(): List<EarningsRecord> = listOf(
        EarningsRecord(
            id = "e1",
            rate = 450f,
            typeOfWork = "Apartment Cleaning",
            workingHours = "Half-Day",
            labourId = "w2",
            contractorName = "Radha Hegde",
            area = "Keshwapur",
            dateMillis = now - 3 * hourMs
        ),
        EarningsRecord(
            id = "e2",
            rate = 600f,
            typeOfWork = "Fan & LED Tube Installation",
            workingHours = "Half-Day",
            labourId = "w5",
            contractorName = "Prakash Rao",
            area = "Deshpande Nagar",
            dateMillis = now - dayMs
        ),
        EarningsRecord(
            id = "e3",
            rate = 550f,
            typeOfWork = "Terrace Garden Maintenance",
            workingHours = "Full-Day",
            labourId = "w1",
            contractorName = "Deepak Bhat",
            area = "Vidyanagar",
            dateMillis = now - 2 * dayMs
        ),
        EarningsRecord(
            id = "e4",
            rate = 300f,
            typeOfWork = "Bathroom Tap Replacement",
            workingHours = "2 Hours",
            labourId = "w3",
            contractorName = "Nitin Kamat",
            area = "Gokul Road",
            dateMillis = now - 3 * dayMs
        ),
        EarningsRecord(
            id = "e5",
            rate = 380f,
            typeOfWork = "Shifting Household Boxes",
            workingHours = "Half-Day",
            labourId = "w7",
            contractorName = "Vijayalakshmi M",
            area = "Shirur Park",
            dateMillis = now - 4 * dayMs
        )
    )
}
