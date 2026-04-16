package ni.edu.uam.ex_primerparcial.ui

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ni.edu.uam.ex_primerparcial.model.AttendanceMockData
import ni.edu.uam.ex_primerparcial.model.AttendanceStatus
import ni.edu.uam.ex_primerparcial.model.StudentAttendance

class AttendanceViewModel : ViewModel() {

    // Lista mutable para manejar el estado de la lista de estudiantes
    private val _attendanceList = mutableStateListOf<StudentAttendance>()
    val attendanceList: List<StudentAttendance> get() = _attendanceList

    // Estado para el mensaje de confirmación (Snackbar)
    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    init {
        // Cargar datos iniciales
        _attendanceList.addAll(AttendanceMockData.students)
    }

    fun registerAttendance(name: String, status: AttendanceStatus) {
        if (name.isBlank()) return

        val newAttendance = StudentAttendance(
            studentName = name,
            status = status
        )
        
        // Agregar al inicio de la lista
        _attendanceList.add(0, newAttendance)

        // Mostrar mensaje de confirmación
        viewModelScope.launch {
            _snackbarMessage.value = "✅ Asistencia registrada para $name como ${status.displayName}"
            delay(3000)
            _snackbarMessage.value = null
        }
    }

    fun removeAttendance(attendance: StudentAttendance) {
        _attendanceList.remove(attendance)
    }
}
