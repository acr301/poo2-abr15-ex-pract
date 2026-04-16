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

    fun registerAttendance(input: String, status: AttendanceStatus, isCifMode: Boolean) {
        if (input.isBlank()) return

        // Basic validation: If CIF mode, input should be digits.
        val isInputDigitsOnly = input.all { it.isDigit() }
        
        // Try to find an existing student by CIF or name
        val existingIndex = if (isCifMode || (isInputDigitsOnly && input.length == 8)) {
            _attendanceList.indexOfFirst { it.cif == input }
        } else {
            _attendanceList.indexOfFirst { it.studentName.equals(input, ignoreCase = true) }
        }

        if (existingIndex != -1) {
            val existing = _attendanceList[existingIndex]
            
            // Check if status is the same
            if (existing.status == status) {
                viewModelScope.launch {
                    _snackbarMessage.value = "ℹ️ ${existing.studentName} ya está marcado como ${status.displayName}"
                    delay(3000)
                    _snackbarMessage.value = null
                }
                return
            }

            // Update existing entry (replace it)
            _attendanceList[existingIndex] = existing.copy(
                status = status,
                registrationDate = System.currentTimeMillis()
            )
            
            // Move it to the top of the list to show recent activity
            val updated = _attendanceList.removeAt(existingIndex)
            _attendanceList.add(0, updated)

            // Mostrar mensaje de confirmación
            viewModelScope.launch {
                _snackbarMessage.value = "✅ Asistencia actualizada para ${existing.studentName} como ${status.displayName}"
                delay(3000)
                _snackbarMessage.value = null
            }
        } else {
            // Student not found - show error because we are not allowing adding new students
            viewModelScope.launch {
                _snackbarMessage.value = "❌ No se encontró ningún estudiante con ese ${if (isCifMode) "CIF" else "nombre"}"
                delay(3000)
                _snackbarMessage.value = null
            }
        }
    }

    // removeAttendance is removed as per requirements

    fun getSuggestions(query: String): List<StudentAttendance> {
        if (query.isBlank()) return emptyList()
        return _attendanceList.filter { 
            it.studentName.contains(query, ignoreCase = true) || it.cif.contains(query)
        }.distinctBy { it.cif }.take(5)
    }
}
