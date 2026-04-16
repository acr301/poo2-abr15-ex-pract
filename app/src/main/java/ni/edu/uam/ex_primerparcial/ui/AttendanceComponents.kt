package ni.edu.uam.ex_primerparcial.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ni.edu.uam.ex_primerparcial.model.AttendanceStatus
import ni.edu.uam.ex_primerparcial.model.StudentAttendance
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun StudentCard(
    attendance: StudentAttendance,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    val formattedDate = dateFormat.format(Date(attendance.registrationDate))

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = attendance.studentName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = formattedDate,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                StatusChip(status = attendance.status)
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Eliminar registro",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun StatusChip(status: AttendanceStatus) {
    val (containerColor, contentColor, icon) = when (status) {
        AttendanceStatus.PRESENTE -> Triple(
            Color(0xFFC8E6C9), // Light Green
            Color(0xFF2E7D32), // Dark Green
            Icons.Default.CheckCircle
        )
        AttendanceStatus.AUSENTE -> Triple(
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer,
            Icons.Default.Cancel
        )
        AttendanceStatus.TARDE -> Triple(
            Color(0xFFFFECB3), // Light Orange/Amber
            Color(0xFFEF6C00), // Dark Orange
            Icons.Default.Schedule
        )
    }

    SuggestionChip(
        onClick = { },
        label = { Text(status.displayName) },
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
        },
        colors = SuggestionChipDefaults.suggestionChipColors(
            containerColor = containerColor,
            labelColor = contentColor,
            iconContentColor = contentColor
        ),
        border = null,
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
fun StatusSelector(
    selectedStatus: AttendanceStatus,
    onStatusSelected: (AttendanceStatus) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AttendanceStatus.entries.forEach { status ->
            val isSelected = status == selectedStatus
            
            val color = when (status) {
                AttendanceStatus.PRESENTE -> Color(0xFF2E7D32)
                AttendanceStatus.AUSENTE -> MaterialTheme.colorScheme.error
                AttendanceStatus.TARDE -> Color(0xFFEF6C00)
            }

            FilterChip(
                selected = isSelected,
                onClick = { onStatusSelected(status) },
                label = { Text(status.displayName) },
                modifier = Modifier.weight(1f),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = color,
                    selectedLabelColor = Color.White,
                    selectedLeadingIconColor = Color.White
                )
            )
        }
    }
}
