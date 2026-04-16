package ni.edu.uam.ex_primerparcial.model

import java.util.UUID

data class StudentAttendance(
    val id: String = UUID.randomUUID().toString(),
    val studentName: String,
    val cif: String,
    val status: AttendanceStatus,
    val registrationDate: Long = System.currentTimeMillis()
)
