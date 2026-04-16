package ni.edu.uam.ex_primerparcial.model

object AttendanceMockData {
    val students = listOf(
        StudentAttendance(studentName = "Andrés García", cif = "12345678", status = AttendanceStatus.PENDIENTE),
        StudentAttendance(studentName = "María López", cif = "87654321", status = AttendanceStatus.PENDIENTE),
        StudentAttendance(studentName = "Juan Pérez", cif = "11223344", status = AttendanceStatus.PENDIENTE),
        StudentAttendance(studentName = "Ana Martínez", cif = "55667788", status = AttendanceStatus.PENDIENTE),
        StudentAttendance(studentName = "Luis Rodríguez", cif = "99001122", status = AttendanceStatus.PENDIENTE)
    )
}
