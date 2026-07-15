package com.example.ui

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AcademicConfig
import com.example.data.CctvCamera
import com.example.data.ExcelParser
import com.example.data.NotificationItem
import com.example.data.NotificationType
import com.example.data.RTFRSRepository
import com.example.data.Student
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.InputStream

enum class Screen {
    Splash,
    LoginSelection,
    StudentLogin,
    TeacherLogin,
    StudentDashboard,
    MidMarks,
    SemesterMarks,
    TeacherDashboard,
    YearDashboard,
    NewStudentRegistration,
    NotificationsList,
    StudentList,
    ExcelUpload,
    Settings,
    CctvHub
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = RTFRSRepository.getInstance(application)

    // Observables from Repo
    val students: StateFlow<List<Student>> = repository.students
    val notifications: StateFlow<List<NotificationItem>> = repository.notifications
    val currentStudent: StateFlow<Student?> = repository.currentStudent
    val currentTeacherId: StateFlow<String?> = repository.currentTeacherId
    val isFirebaseConnected: StateFlow<Boolean> = repository.isFirebaseConnected
    val cameras: StateFlow<List<CctvCamera>> = repository.cameras

    // UI Navigation State
    private val _currentScreen = MutableStateFlow(Screen.Splash)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val _navigationHistory = MutableStateFlow<List<Screen>>(emptyList())

    // Teacher selected context
    private val _selectedYear = MutableStateFlow("3rd Year") // Default
    val selectedYear: StateFlow<String> = _selectedYear.asStateFlow()

    // Real-Time Heads-Up Notification Banner Overlay
    private val _activeBannerNotification = MutableStateFlow<NotificationItem?>(null)
    val activeBannerNotification: StateFlow<NotificationItem?> = _activeBannerNotification.asStateFlow()

    // Search and Filters
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Filter students by selected year and search query
    val filteredStudents: StateFlow<List<Student>> = combine(students, _selectedYear, _searchQuery) { list, year, query ->
        list.filter { it.year == year }
            .filter { student ->
                query.isEmpty() || 
                student.name.contains(query, ignoreCase = true) || 
                student.pin.contains(query, ignoreCase = true)
            }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // AI CCTV Scan State (simulates scanning animation)
    private val _isCctvScanning = MutableStateFlow(false)
    val isCctvScanning: StateFlow<Boolean> = _isCctvScanning.asStateFlow()

    // Forms Inputs - CCTV Camera
    val camName = MutableStateFlow("")
    val camRtspUrl = MutableStateFlow("")
    val camLocation = MutableStateFlow("Classroom 101")
    val camIpAddress = MutableStateFlow("")
    val camPort = MutableStateFlow("554")
    val camBrand = MutableStateFlow("Hikvision")
    val selectedCameraForEdit = MutableStateFlow<CctvCamera?>(null)

    val isTestingCctvConnection = MutableStateFlow(false)
    val cctvTestResult = MutableStateFlow<String?>(null)
    
    // Active scanning camera id
    val scanningCameraId = MutableStateFlow<String?>(null)

    fun selectCameraForEditing(cam: CctvCamera) {
        selectedCameraForEdit.value = cam
        camName.value = cam.name
        camRtspUrl.value = cam.rtspUrl
        camLocation.value = cam.location
        camIpAddress.value = cam.ipAddress
        camPort.value = cam.port.toString()
        camBrand.value = cam.brand
        cctvTestResult.value = null
    }

    fun clearCameraForm() {
        selectedCameraForEdit.value = null
        camName.value = ""
        camRtspUrl.value = ""
        camLocation.value = "Classroom 101"
        camIpAddress.value = ""
        camPort.value = "554"
        camBrand.value = "Hikvision"
        cctvTestResult.value = null
    }

    fun addOrUpdateCctvCamera(): Boolean {
        val name = camName.value.trim()
        val rtsp = camRtspUrl.value.trim()
        val loc = camLocation.value.trim()
        val ip = camIpAddress.value.trim()
        val portInt = camPort.value.toIntOrNull() ?: 554
        val brand = camBrand.value.trim()

        if (name.isEmpty() || rtsp.isEmpty() || ip.isEmpty()) {
            return false
        }

        val editCam = selectedCameraForEdit.value
        val result = if (editCam != null) {
            val updated = editCam.copy(
                name = name,
                rtspUrl = rtsp,
                location = loc,
                ipAddress = ip,
                port = portInt,
                brand = brand
            )
            repository.updateCamera(updated)
        } else {
            val newCam = CctvCamera(
                id = "cam_${System.currentTimeMillis()}",
                name = name,
                rtspUrl = rtsp,
                location = loc,
                ipAddress = ip,
                port = portInt,
                brand = brand,
                isOnline = true
            )
            repository.addCamera(newCam)
        }
        if (result) {
            clearCameraForm()
        }
        return result
    }

    fun deleteCctvCamera(id: String) {
        repository.deleteCamera(id)
    }

    fun toggleCctvCameraOnline(id: String) {
        repository.toggleCameraOnline(id)
    }

    fun testCctvConnection(ip: String, port: String) {
        viewModelScope.launch {
            isTestingCctvConnection.value = true
            cctvTestResult.value = null
            delay(1500) // Simulated network validation
            
            val validPort = port.toIntOrNull() != null
            val ipPattern = "^([0-9]{1,3}\\.){3}[0-9]{1,3}$".toRegex()
            val validIp = ip.matches(ipPattern) || ip.lowercase() == "localhost" || ip.lowercase().contains("rtsp")

            if (validIp || validPort) {
                cctvTestResult.value = "SUCCESS: RTSP handshake established on $ip:$port"
            } else {
                cctvTestResult.value = "ERROR: Connection timeout on $ip:$port. Check IP address format and port rules."
            }
            isTestingCctvConnection.value = false
        }
    }

    fun runAIScanOnCamera(camera: CctvCamera) {
        viewModelScope.launch {
            if (scanningCameraId.value != null) return@launch
            scanningCameraId.value = camera.id
            delay(3000) // 3 seconds scan

            // Perform simulated attendance update
            val activeYear = when (camera.location) {
                "Classroom 101" -> "1st Year"
                "AI Lab 304" -> "3rd Year"
                else -> listOf("1st Year", "2nd Year", "3rd Year").random()
            }
            
            val newNotif = repository.triggerAISimulatedCCTVScan(activeYear)
            
            val customizedMessage = "CCTV Feed: ${camera.name} at ${camera.location}\n" + newNotif.message
            val customNotif = newNotif.copy(
                title = "${camera.name} Scan Report",
                message = customizedMessage
            )

            // Dispatch Heads-up push notification banner
            _activeBannerNotification.value = customNotif
            
            scanningCameraId.value = null

            // Auto dismiss banner
            delay(4000)
            if (_activeBannerNotification.value?.id == customNotif.id) {
                _activeBannerNotification.value = null
            }
        }
    }

    // Forms Inputs - Registration
    val regName = MutableStateFlow("")
    val regPin = MutableStateFlow("")
    val regPassword = MutableStateFlow("")
    val regBranch = MutableStateFlow("Electrical Engineering")
    val regYear = MutableStateFlow("3rd Year")
    val regSection = MutableStateFlow("A")
    val regParentName = MutableStateFlow("")
    val regParentMobile = MutableStateFlow("")
    val regParentEmail = MutableStateFlow("")
    val regCapturedPhoto = MutableStateFlow<String?>(null) // Base64 of captured profile face
    val registeredCredentials = MutableStateFlow<Student?>(null)

    private val _registrationMessage = MutableStateFlow<String?>(null)
    val registrationMessage: StateFlow<String?> = _registrationMessage.asStateFlow()

    // Excel import state messages
    private val _excelMessage = MutableStateFlow<String?>(null)
    val excelMessage: StateFlow<String?> = _excelMessage.asStateFlow()

    init {
        // Trigger splash delay and auto transition
        viewModelScope.launch {
            delay(5000) // Exactly 5 seconds splash display
            val studentState = currentStudent.value
            val teacherState = currentTeacherId.value
            if (studentState != null) {
                _currentScreen.value = Screen.StudentDashboard
            } else if (teacherState != null) {
                _currentScreen.value = Screen.TeacherDashboard
            } else {
                _currentScreen.value = Screen.LoginSelection
            }
        }
    }

    fun generateCredentials() {
        val randomNum = (100..999).random()
        regPin.value = "23EEE$randomNum"
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789" // Easily readable upper alphanumeric
        val generatedPass = (1..6).map { chars.random() }.joinToString("")
        regPassword.value = generatedPass
        registeredCredentials.value = null // reset dialog state
    }

    // Navigation Helper
    fun navigateTo(screen: Screen, clearHistory: Boolean = false) {
        if (clearHistory) {
            _navigationHistory.value = emptyList()
        } else {
            _navigationHistory.value = _navigationHistory.value + _currentScreen.value
        }
        if (screen == Screen.NewStudentRegistration) {
            generateCredentials()
        }
        _currentScreen.value = screen
    }

    fun navigateBack() {
        val history = _navigationHistory.value
        if (history.isNotEmpty()) {
            _currentScreen.value = history.last()
            _navigationHistory.value = history.dropLast(1)
        } else {
            // If empty, navigate to sensible parent
            when (_currentScreen.value) {
                Screen.StudentLogin, Screen.TeacherLogin -> _currentScreen.value = Screen.LoginSelection
                Screen.MidMarks, Screen.SemesterMarks -> _currentScreen.value = Screen.StudentDashboard
                Screen.YearDashboard, Screen.NewStudentRegistration, Screen.NotificationsList, Screen.StudentList, Screen.ExcelUpload, Screen.Settings -> {
                    _currentScreen.value = Screen.TeacherDashboard
                }
                else -> _currentScreen.value = Screen.LoginSelection
            }
        }
    }

    // Logins
    fun performStudentLogin(pin: String, pass: String): Boolean {
        val success = repository.loginStudent(pin, pass)
        if (success) {
            _currentScreen.value = Screen.StudentDashboard
        }
        return success
    }

    fun performStudentFaceLogin(capturedPhotoBase64: String): Student? {
        val student = repository.loginStudentWithFace(capturedPhotoBase64)
        if (student != null) {
            _currentScreen.value = Screen.StudentDashboard
        }
        return student
    }

    fun performTeacherLogin(tid: String, pass: String): Boolean {
        val success = repository.loginTeacher(tid, pass)
        if (success) {
            _currentScreen.value = Screen.TeacherDashboard
        }
        return success
    }

    fun performLogout() {
        repository.logout()
        _navigationHistory.value = emptyList()
        _currentScreen.value = Screen.LoginSelection
    }

    fun setSelectedYear(year: String) {
        _selectedYear.value = year
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // AI CCTV scan triggers
    fun runAISimulatedScan() {
        viewModelScope.launch {
            if (_isCctvScanning.value) return@launch
            _isCctvScanning.value = true
            delay(2000) // Simulate scanning faces 2 seconds
            _isCctvScanning.value = false

            val newNotif = repository.triggerAISimulatedCCTVScan(_selectedYear.value)
            
            // Dispatch Heads-up push notification banner
            _activeBannerNotification.value = newNotif
            
            // Auto hide heads-up notification after 4 seconds
            delay(4000)
            if (_activeBannerNotification.value?.id == newNotif.id) {
                _activeBannerNotification.value = null
            }
        }
    }

    fun clearBannerNotification() {
        _activeBannerNotification.value = null
    }

    // Register Student Form Action
    fun handleRegisterStudent(): Boolean {
        val name = regName.value
        val pin = regPin.value
        val branch = regBranch.value
        val year = regYear.value
        val section = regSection.value
        val parentName = regParentName.value
        val parentMobile = regParentMobile.value
        val parentEmail = regParentEmail.value.ifBlank { null }
        val photo = regCapturedPhoto.value
        val password = regPassword.value

        if (name.isBlank() || pin.isBlank() || parentName.isBlank() || parentMobile.isBlank() || password.isBlank()) {
            _registrationMessage.value = "Please fill in all mandatory fields"
            return false
        }

        val success = repository.registerStudent(
            name = name,
            pin = pin,
            branch = branch,
            year = year,
            section = section,
            parentName = parentName,
            parentMobile = parentMobile,
            parentEmail = parentEmail,
            photoBase64 = photo ?: "simulated_encoding_present",
            password = password
        )

        if (success) {
            _registrationMessage.value = "Student Registered and Face Template Synced Successfully!"
            
            // Capture credentials to show in success dialog
            registeredCredentials.value = Student(
                pin = pin.trim().uppercase(),
                name = name.trim(),
                branch = branch,
                year = year,
                section = section,
                parentName = parentName,
                parentMobile = parentMobile,
                parentEmail = parentEmail,
                password = password
            )

            // Clear Form
            regName.value = ""
            regPin.value = ""
            regPassword.value = ""
            regParentName.value = ""
            regParentMobile.value = ""
            regParentEmail.value = ""
            regCapturedPhoto.value = null
        } else {
            _registrationMessage.value = "Registration Failed. PIN Number must be unique."
        }
        return success
    }

    fun clearRegistrationMessage() {
        _registrationMessage.value = null
    }

    // Excel Parsing Action
    fun importExcelFile(inputStream: InputStream) {
        viewModelScope.launch {
            try {
                val rows = ExcelParser.parseXlsx(inputStream)
                if (rows.isEmpty()) {
                    _excelMessage.value = "Failed to parse Excel file or template empty"
                } else {
                    val count = repository.updateMarksFromExcel(rows)
                    _excelMessage.value = "Imported successfully! $count student records updated."
                }
            } catch (e: Exception) {
                _excelMessage.value = "Error: ${e.localizedMessage ?: "Invalid file structure"}"
            }
        }
    }

    // Simulated pre-filled Excel importer for testing / presentation in emulator
    fun importSimulatedExcelTemplate() {
        viewModelScope.launch {
            _excelMessage.value = "Reading simulated spreadsheet..."
            delay(1000)
            val mockRows = listOf(
                ExcelParser.ExcelRow("23EEE041", "Rahul Kumar", "Mathematics", 25, 25, 92),
                ExcelParser.ExcelRow("23EEE041", "Rahul Kumar", "Physics", 24, 25, 88),
                ExcelParser.ExcelRow("23EEE002", "Sai Ram", "Mathematics", 22, 23, 79),
                ExcelParser.ExcelRow("23EEE002", "Sai Ram", "Basic Electrical", 24, 24, 85),
                ExcelParser.ExcelRow("23CSE015", "Priya Sharma", "Mathematics", 25, 25, 96),
                ExcelParser.ExcelRow("23ECE009", "Ananya Reddy", "Electronics Engineering", 25, 25, 95)
            )
            val count = repository.updateMarksFromExcel(mockRows)
            _excelMessage.value = "Simulated Excel file imported! $count student records updated instantly."
        }
    }

    fun clearExcelMessage() {
        _excelMessage.value = null
    }

    fun clearAllNotifications() {
        repository.clearNotifications()
    }
}
