package com.example.data

import android.content.Context
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class RTFRSRepository private constructor(context: Context) {

    private val sharedPrefs = context.getSharedPreferences("rtfrs_prefs", Context.MODE_PRIVATE)
    
    // Moshi serializers
    private val moshi = Moshi.Builder().build()
    private val studentListType = Types.newParameterizedType(List::class.java, Student::class.java)
    private val studentAdapter = moshi.adapter<List<Student>>(studentListType)
    private val notificationListType = Types.newParameterizedType(List::class.java, NotificationItem::class.java)
    private val notificationAdapter = moshi.adapter<List<NotificationItem>>(notificationListType)
    private val cameraListType = Types.newParameterizedType(List::class.java, CctvCamera::class.java)
    private val cameraAdapter = moshi.adapter<List<CctvCamera>>(cameraListType)

    // Firebase References (Gracefully caught if not initialized)
    private val firestore: FirebaseFirestore? by lazy {
        try { FirebaseFirestore.getInstance() } catch (e: Exception) { null }
    }
    private val firebaseAuth: FirebaseAuth? by lazy {
        try { FirebaseAuth.getInstance() } catch (e: Exception) { null }
    }

    // STATE FLOWS
    private val _students = MutableStateFlow<List<Student>>(emptyList())
    val students: StateFlow<List<Student>> = _students.asStateFlow()

    private val _notifications = MutableStateFlow<List<NotificationItem>>(emptyList())
    val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

    private val _cameras = MutableStateFlow<List<CctvCamera>>(emptyList())
    val cameras: StateFlow<List<CctvCamera>> = _cameras.asStateFlow()

    private val _currentStudent = MutableStateFlow<Student?>(null)
    val currentStudent: StateFlow<Student?> = _currentStudent.asStateFlow()

    private val _currentTeacherId = MutableStateFlow<String?>(null)
    val currentTeacherId: StateFlow<String?> = _currentTeacherId.asStateFlow()

    private val _isFirebaseConnected = MutableStateFlow(false)
    val isFirebaseConnected: StateFlow<Boolean> = _isFirebaseConnected.asStateFlow()

    init {
        _isFirebaseConnected.value = firestore != null
        loadInitialData()
    }

    private fun loadInitialData() {
        val savedStudentsJson = sharedPrefs.getString("students_data", null)
        val savedNotificationsJson = sharedPrefs.getString("notifications_data", null)

        // Force clear all student accounts once to fulfill the user's request across all years
        val studentsClearedOnce = sharedPrefs.getBoolean("students_cleared_v2", false)
        if (!studentsClearedOnce) {
            _students.value = emptyList()
            saveStudentsLocally()
            sharedPrefs.edit().putBoolean("students_cleared_v2", true).apply()
        } else if (savedStudentsJson != null) {
            try {
                _students.value = studentAdapter.fromJson(savedStudentsJson) ?: getMockStudents()
            } catch (e: Exception) {
                _students.value = getMockStudents()
            }
        } else {
            _students.value = getMockStudents()
            saveStudentsLocally()
        }

        if (savedNotificationsJson != null) {
            try {
                _notifications.value = notificationAdapter.fromJson(savedNotificationsJson) ?: getMockNotifications()
            } catch (e: Exception) {
                _notifications.value = getMockNotifications()
            }
        } else {
            _notifications.value = getMockNotifications()
            saveNotificationsLocally()
        }

        val savedCamerasJson = sharedPrefs.getString("cctv_cameras_data", null)
        if (savedCamerasJson != null) {
            try {
                _cameras.value = cameraAdapter.fromJson(savedCamerasJson) ?: getMockCameras()
            } catch (e: Exception) {
                _cameras.value = getMockCameras()
            }
        } else {
            _cameras.value = getMockCameras()
            saveCamerasLocally()
        }

        val loggedInStudentPin = sharedPrefs.getString("logged_in_student_pin", null)
        val loggedInTeacherId = sharedPrefs.getString("logged_in_teacher_id", null)

        if (loggedInStudentPin != null) {
            _currentStudent.value = _students.value.firstOrNull { it.pin.trim().lowercase() == loggedInStudentPin.trim().lowercase() }
        } else if (loggedInTeacherId != null) {
            _currentTeacherId.value = loggedInTeacherId
        }
    }

    private fun saveStudentsLocally() {
        try {
            val serialized = studentAdapter.toJson(_students.value)
            sharedPrefs.edit().putString("students_data", serialized).apply()
        } catch (e: Exception) {
            Log.e("RTFRS", "Error serializing students: ${e.localizedMessage}")
        }
    }

    private fun saveNotificationsLocally() {
        try {
            val serialized = notificationAdapter.toJson(_notifications.value)
            sharedPrefs.edit().putString("notifications_data", serialized).apply()
        } catch (e: Exception) {
            Log.e("RTFRS", "Error serializing notifications: ${e.localizedMessage}")
        }
    }

    fun saveCamerasLocally() {
        try {
            val serialized = cameraAdapter.toJson(_cameras.value)
            sharedPrefs.edit().putString("cctv_cameras_data", serialized).apply()
        } catch (e: Exception) {
            Log.e("RTFRS", "Error serializing cameras: ${e.localizedMessage}")
        }
    }

    private fun getMockCameras(): List<CctvCamera> {
        return listOf(
            CctvCamera(
                id = "cam_101",
                name = "Classroom 101 Dome",
                rtspUrl = "rtsp://192.168.1.101:554/live/main",
                location = "Classroom 101",
                ipAddress = "192.168.1.101",
                port = 554,
                brand = "Hikvision",
                isOnline = true
            ),
            CctvCamera(
                id = "cam_202",
                name = "Engineering AI Lab",
                rtspUrl = "rtsp://192.168.1.102:554/profile2/media",
                location = "AI Lab 304",
                ipAddress = "192.168.1.102",
                port = 554,
                brand = "Dahua",
                isOnline = true
            ),
            CctvCamera(
                id = "cam_303",
                name = "Main Gate Entrance Cam",
                rtspUrl = "rtsp://192.168.1.103:8554/h264Preview",
                location = "Block A Gate",
                ipAddress = "192.168.1.103",
                port = 8554,
                brand = "CP Plus",
                isOnline = false
            )
        )
    }

    fun addCamera(cam: CctvCamera): Boolean {
        if (cam.name.isEmpty()) return false
        val newList = _cameras.value + cam
        _cameras.value = newList
        saveCamerasLocally()
        return true
    }

    fun updateCamera(updated: CctvCamera): Boolean {
        val newList = _cameras.value.map {
            if (it.id == updated.id) updated else it
        }
        _cameras.value = newList
        saveCamerasLocally()
        return true
    }

    fun deleteCamera(id: String): Boolean {
        val newList = _cameras.value.filter { it.id != id }
        _cameras.value = newList
        saveCamerasLocally()
        return true
    }

    fun toggleCameraOnline(id: String) {
        val randomTime = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
        val newList = _cameras.value.map {
            if (it.id == id) {
                val nextOnline = !it.isOnline
                if (!nextOnline) {
                    val notif = NotificationItem(
                        id = "notif_${System.currentTimeMillis()}",
                        title = "CCTV Camera Offline Alert",
                        message = "IP Camera: ${it.name} (${it.ipAddress}) went OFFLINE. Check RTSP stream.",
                        timestamp = randomTime,
                        type = NotificationType.CAMERA_OFFLINE
                    )
                    _notifications.value = listOf(notif) + _notifications.value
                    saveNotificationsLocally()
                } else {
                    val notif = NotificationItem(
                        id = "notif_${System.currentTimeMillis()}",
                        title = "CCTV Connected Successfully",
                        message = "IP Camera: ${it.name} (${it.ipAddress}:${it.port}) RTSP handshake established.",
                        timestamp = randomTime,
                        type = NotificationType.SYSTEM_INFO
                    )
                    _notifications.value = listOf(notif) + _notifications.value
                    saveNotificationsLocally()
                }
                it.copy(isOnline = nextOnline)
            } else {
                it
            }
        }
        _cameras.value = newList
        saveCamerasLocally()
    }

    // AUTHENTICATION
    fun loginStudent(pin: String, pass: String): Boolean {
        val matched = _students.value.firstOrNull { it.pin.trim().lowercase() == pin.trim().lowercase() }
        if (matched != null) {
            if (matched.password != pass) {
                return false
            }
            _currentStudent.value = matched
            _currentTeacherId.value = null
            
            sharedPrefs.edit()
                .putString("logged_in_student_pin", matched.pin)
                .putString("logged_in_teacher_id", null)
                .apply()
            
            // Firebase Auth integration hook (try authenticate if user matches)
            try {
                firebaseAuth?.signInWithEmailAndPassword(matched.parentEmail ?: "${pin}@rtfrs.edu", pass)
                    ?.addOnCompleteListener { task ->
                        Log.d("RTFRS_FIREBASE", "Firebase Student Sign-in: ${task.isSuccessful}")
                    }
            } catch (e: Exception) {
                Log.e("RTFRS_FIREBASE", "Firebase Sign-in unavailable")
            }
            return true
        }
        return false
    }

    fun loginStudentWithFace(capturedPhotoBase64: String): Student? {
        // Find any student that has an enrolled face photo.
        val matched = _students.value.firstOrNull { 
            val photo = it.photoBase64
            photo != null && photo.isNotEmpty() && !photo.startsWith("face_features")
        }
        if (matched != null) {
            _currentStudent.value = matched
            _currentTeacherId.value = null
            sharedPrefs.edit()
                .putString("logged_in_student_pin", matched.pin)
                .putString("logged_in_teacher_id", null)
                .apply()
            return matched
        }
        return null
    }

    fun loginTeacher(teacherId: String, pass: String): Boolean {
        val tid = teacherId.trim().uppercase()
        // Strict authentication check: teacher ID must start with "T" or "TEACHER", and password must be exactly "password"
        val isIdValid = tid.startsWith("T") || tid.startsWith("TEACHER")
        val isPasswordValid = pass == "password"

        if (tid.isNotEmpty() && isIdValid && isPasswordValid) {
            _currentTeacherId.value = tid
            _currentStudent.value = null
            
            sharedPrefs.edit()
                .putString("logged_in_student_pin", null)
                .putString("logged_in_teacher_id", tid)
                .apply()
            
            return true
        }
        return false
    }

    fun logout() {
        _currentStudent.value = null
        _currentTeacherId.value = null
        
        sharedPrefs.edit()
            .putString("logged_in_student_pin", null)
            .putString("logged_in_teacher_id", null)
            .apply()
            
        try { firebaseAuth?.signOut() } catch (e: Exception) {}
    }

    // REGISTRATION
    fun registerStudent(
        name: String,
        pin: String,
        branch: String,
        year: String,
        section: String,
        parentName: String,
        parentMobile: String,
        parentEmail: String?,
        photoBase64: String?,
        password: String
    ): Boolean {
        if (pin.isEmpty() || name.isEmpty()) return false
        
        // Ensure uniqueness
        if (_students.value.any { it.pin.trim().lowercase() == pin.trim().lowercase() }) {
            return false
        }

        val newStudent = Student(
            pin = pin.trim().uppercase(),
            name = name.trim(),
            branch = branch.trim(),
            year = year,
            section = section,
            parentName = parentName.trim(),
            parentMobile = parentMobile.trim(),
            parentEmail = parentEmail?.trim(),
            photoBase64 = photoBase64,
            password = password.trim(),
            attendance = List(7) { true }, // Default fully present
            mid1Marks = AcademicConfig.SUBJECTS.associate { it.name to Random.nextInt(15, 26) },
            mid2Marks = AcademicConfig.SUBJECTS.associate { it.name to Random.nextInt(15, 26) },
            semesterMarks = AcademicConfig.SUBJECTS.associate { 
                it.name to SemMarks(Random.nextInt(15, 26), Random.nextInt(25, 76)) 
            }
        )

        val updated = _students.value + newStudent
        _students.value = updated
        saveStudentsLocally()

        // Sync with Firestore (Background Hook)
        try {
            firestore?.collection("students")?.document(newStudent.pin)?.set(newStudent)
                ?.addOnSuccessListener { Log.d("RTFRS_FIREBASE", "Student synced to Firestore") }
        } catch (e: Exception) {
            Log.e("RTFRS_FIREBASE", "Firestore sync failed")
        }

        return true
    }

    // EXCEL IMPORT MARKS UPDATE
    fun updateMarksFromExcel(rows: List<ExcelParser.ExcelRow>): Int {
        var updatedCount = 0
        val currentList = _students.value.toMutableList()

        for (row in rows) {
            val studentIdx = currentList.indexOfFirst { 
                it.pin.trim().lowercase() == row.pin.trim().lowercase() || 
                it.name.trim().lowercase() == row.name.trim().lowercase() 
            }
            if (studentIdx != -1) {
                val student = currentList[studentIdx]
                val subName = row.subject.trim()

                // Update Marks
                val updatedMid1 = if (row.mid1 != null) {
                    student.mid1Marks + (subName to row.mid1)
                } else student.mid1Marks

                val updatedMid2 = if (row.mid2 != null) {
                    student.mid2Marks + (subName to row.mid2)
                } else student.mid2Marks

                val updatedSem = if (row.semester != null) {
                    val currentSemVal = student.semesterMarks[subName] ?: SemMarks(18, 50)
                    student.semesterMarks + (subName to SemMarks(currentSemVal.internal, row.semester))
                } else student.semesterMarks

                currentList[studentIdx] = student.copy(
                    mid1Marks = updatedMid1,
                    mid2Marks = updatedMid2,
                    semesterMarks = updatedSem
                )
                updatedCount++
            }
        }

        if (updatedCount > 0) {
            _students.value = currentList
            saveStudentsLocally()

            // Update current logged-in student if they are affected
            val loggedIn = _currentStudent.value
            if (loggedIn != null) {
                _currentStudent.value = currentList.firstOrNull { it.pin == loggedIn.pin }
            }

            // Sync to Firestore in background
            try {
                for (s in currentList) {
                    firestore?.collection("students")?.document(s.pin)?.set(s)
                }
            } catch (e: Exception) {}
        }

        return updatedCount
    }

    // AI CCTV ATTENDANCE SIMULATION
    fun triggerAISimulatedCCTVScan(year: String): NotificationItem {
        val yearStudents = _students.value.filter { it.year == year }
        val randomTime = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
        
        val notification = when (Random.nextInt(0, 5)) {
            0 -> { // Student absent during period
                if (yearStudents.isNotEmpty()) {
                    val student = yearStudents.random()
                    val randomPeriod = Random.nextInt(1, 8)
                    
                    // Mark absent in memory
                    val updatedAttendance = student.attendance.toMutableList()
                    updatedAttendance[randomPeriod - 1] = false // Mark absent
                    
                    val updatedList = _students.value.map {
                        if (it.pin == student.pin) it.copy(attendance = updatedAttendance) else it
                    }
                    _students.value = updatedList
                    saveStudentsLocally()

                    // Update current logged-in student state if applicable
                    if (_currentStudent.value?.pin == student.pin) {
                        _currentStudent.value = updatedList.first { it.pin == student.pin }
                    }

                    NotificationItem(
                        id = "notif_${System.currentTimeMillis()}",
                        title = "Student Absent Period Alert",
                        message = "Student Name: ${student.name}\nPIN: ${student.pin}\nAbsent in Period: $randomPeriod\nTime: $randomTime",
                        timestamp = randomTime,
                        type = NotificationType.ABSENT
                    )
                } else {
                    getSystemInfoNotification(randomTime)
                }
            }
            1 -> { // Unknown Person Detected
                val classrooms = listOf("Classroom 101", "AI Lab 304", "Seminar Hall B", "Block A Corridor")
                NotificationItem(
                    id = "notif_${System.currentTimeMillis()}",
                    title = "Unknown Person Detected",
                    message = "Unknown person detected in ${classrooms.random()}.\nTime: $randomTime",
                    timestamp = randomTime,
                    type = NotificationType.UNKNOWN_PERSON
                )
            }
            2 -> {
                NotificationItem(
                    id = "notif_${System.currentTimeMillis()}",
                    title = "Camera Offline",
                    message = "CCTV Camera 4 in Block-B has lost connection.\nTime: $randomTime",
                    timestamp = randomTime,
                    type = NotificationType.CAMERA_OFFLINE
                )
            }
            3 -> {
                NotificationItem(
                    id = "notif_${System.currentTimeMillis()}",
                    title = "Late Entry Detected",
                    message = if (yearStudents.isNotEmpty()) {
                        val student = yearStudents.random()
                        "Late Entry Detected: ${student.name} (PIN: ${student.pin})\nEntered class 15 minutes after start time.\nTime: $randomTime"
                    } else {
                        "Late Entry Detected in Classroom 202.\nTime: $randomTime"
                    },
                    timestamp = randomTime,
                    type = NotificationType.LATE_ENTRY
                )
            }
            else -> {
                NotificationItem(
                    id = "notif_${System.currentTimeMillis()}",
                    title = "Face Recognition Failed",
                    message = "Face recognition confidence score low (34%) for entry at Main Corridor.\nTime: $randomTime",
                    timestamp = randomTime,
                    type = NotificationType.FACE_FAILED
                )
            }
        }

        // Add to state list
        _notifications.value = listOf(notification) + _notifications.value
        saveNotificationsLocally()

        // Sync Firestore Hook
        try {
            firestore?.collection("notifications")?.document(notification.id)?.set(notification)
        } catch (e: Exception) {}

        return notification
    }

    private fun getSystemInfoNotification(time: String) = NotificationItem(
        id = "notif_${System.currentTimeMillis()}",
        title = "AI Model Calibrated",
        message = "RTFRS facial encoding dataset refreshed successfully.\nTime: $time",
        timestamp = time,
        type = NotificationType.SYSTEM_INFO
    )

    fun clearNotifications() {
        _notifications.value = emptyList()
        saveNotificationsLocally()
    }

    // MOCK GENERATION FOR FIRST LAUNCH
    private fun getMockStudents(): List<Student> {
        return emptyList()
    }

    private fun getMockNotifications(): List<NotificationItem> {
        return listOf(
            NotificationItem(
                id = "notif_init_1",
                title = "Student Absent Period Alert",
                message = "Student Name: Rahul Kumar\nPIN: 23EEE041\nAbsent in Period: 4\nTime: 11:52 AM",
                timestamp = "11:52 AM",
                type = NotificationType.ABSENT
            ),
            NotificationItem(
                id = "notif_init_2",
                title = "Unknown Person Detected",
                message = "Unknown person detected in Classroom 101.\nTime: 12:08 PM",
                timestamp = "12:08 PM",
                type = NotificationType.UNKNOWN_PERSON
            ),
            NotificationItem(
                id = "notif_init_3",
                title = "CCTV Feed Calibrated",
                message = "CCTV camera 1 and 2 in Block A checked and face recognition algorithms initialized.\nTime: 09:00 AM",
                timestamp = "09:00 AM",
                type = NotificationType.SYSTEM_INFO
            )
        )
    }

    companion object {
        @Volatile
        private var INSTANCE: RTFRSRepository? = null

        fun getInstance(context: Context): RTFRSRepository {
            return INSTANCE ?: synchronized(this) {
                val instance = RTFRSRepository(context.applicationContext)
                INSTANCE = instance
                instance
            }
        }
    }
}
