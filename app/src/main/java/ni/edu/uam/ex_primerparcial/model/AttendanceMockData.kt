package ni.edu.uam.ex_primerparcial.model

object AttendanceMockData {
    val students = listOf(
        StudentAttendance(studentName = "Andrés García", status = AttendanceStatus.PRESENTE),
        StudentAttendance(studentName = "María López", status = AttendanceStatus.AUSENTE),
        StudentAttendance(studentName = "Juan Pérez", status = AttendanceStatus.TARDE),
        StudentAttendance(studentName = "Ana Martínez", status = AttendanceStatus.PRESENTE),
        StudentAttendance(studentName = "Luis Rodríguez", status = AttendanceStatus.PRESENTE)
    )
}
