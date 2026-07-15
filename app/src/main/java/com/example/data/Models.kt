package com.example.data

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class Student(
    val pin: String, // Unique identifier e.g. "23EEE041"
    val name: String,
    val branch: String,
    val year: String, // "1st Year", "2nd Year", "3rd Year"
    val section: String,
    val parentName: String,
    val parentMobile: String,
    val parentEmail: String? = null,
    val photoBase64: String? = null,
    val password: String = "1234",
    val attendance: List<Boolean> = List(7) { true }, // 7 periods (true = Present, false = Absent)
    val mid1Marks: Map<String, Int> = emptyMap(), // Subject -> Mark (out of 25)
    val mid2Marks: Map<String, Int> = emptyMap(), // Subject -> Mark (out of 25)
    val semesterMarks: Map<String, SemMarks> = emptyMap() // Subject -> SemMarks
)

@JsonClass(generateAdapter = true)
data class SemMarks(
    val internal: Int,
    val external: Int
)

@JsonClass(generateAdapter = true)
data class NotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val timestamp: String,
    val type: NotificationType
)

enum class NotificationType {
    ABSENT,
    UNKNOWN_PERSON,
    CAMERA_OFFLINE,
    FACE_FAILED,
    LATE_ENTRY,
    SYSTEM_INFO
}

@JsonClass(generateAdapter = true)
data class SubjectDetail(
    val code: String,
    val name: String,
    val passingMarks: Int = 40,
    val totalMarks: Int = 100
)

// List of standard college engineering subjects for simulation
object AcademicConfig {
    val SUBJECTS = listOf(
        SubjectDetail("MA101", "Mathematics"),
        SubjectDetail("PH102", "Physics"),
        SubjectDetail("EE103", "Basic Electrical"),
        SubjectDetail("CS104", "Computer Programming"),
        SubjectDetail("EC105", "Electronics Engineering"),
        SubjectDetail("ME106", "Engineering Graphics"),
        SubjectDetail("EN107", "English Communication")
    )
}

@JsonClass(generateAdapter = true)
data class CctvCamera(
    val id: String,
    val name: String,
    val rtspUrl: String,
    val location: String,
    val ipAddress: String,
    val port: Int,
    val brand: String,
    val isOnline: Boolean = true
)

