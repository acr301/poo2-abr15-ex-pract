package ni.edu.uam.ex_primerparcial.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import ni.edu.uam.ex_primerparcial.model.AttendanceStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceScreen(
    viewModel: AttendanceViewModel = viewModel()
) {
    var studentInput by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf<AttendanceStatus?>(null) }
    var isCifMode by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }
    
    val attendanceList = viewModel.attendanceList
    val snackbarMessage by viewModel.snackbarMessage.collectAsState()
    val suggestions = viewModel.getSuggestions(studentInput)

    LaunchedEffect(studentInput, isCifMode) {
        val existing = if (isCifMode) {
            attendanceList.find { it.cif == studentInput }
        } else {
            attendanceList.find { it.studentName.equals(studentInput, ignoreCase = true) }
        }
        if (existing != null) {
            selectedStatus = if (existing.status == AttendanceStatus.PENDIENTE) AttendanceStatus.PRESENTE else existing.status
        } else if (selectedStatus == null) {
            selectedStatus = AttendanceStatus.PRESENTE
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Control de Asistencia", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Formulario de Registro
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Actualizar Asistencia",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        
                        FilterChip(
                            selected = isCifMode,
                            onClick = { 
                                isCifMode = !isCifMode 
                                studentInput = ""
                                selectedStatus = AttendanceStatus.PRESENTE
                            },
                            label = { Text(if (isCifMode) "Modo CIF" else "Modo Nombre") },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (isCifMode) Icons.Default.Badge else Icons.Default.Person,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        )
                    }

                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = studentInput,
                            onValueChange = { 
                                studentInput = it
                                expanded = it.isNotBlank() && suggestions.isNotEmpty()
                            },
                            label = { Text(if (isCifMode) "Buscar por CIF" else "Buscar por Nombre") },
                            placeholder = { Text(if (isCifMode) "Ej: 12345678" else "Ej: María González") },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = { 
                                Icon(
                                    if (isCifMode) Icons.Default.Badge else Icons.Default.Person, 
                                    contentDescription = null
                                ) 
                            },
                            trailingIcon = {
                                if (studentInput.isNotBlank()) {
                                    IconButton(onClick = { studentInput = ""; selectedStatus = AttendanceStatus.PRESENTE }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Limpiar")
                                    }
                                }
                            },
                            singleLine = true
                        )

                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            modifier = Modifier.fillMaxWidth(0.9f),
                            properties = PopupProperties(focusable = false)
                        ) {
                            suggestions.forEach { suggestion ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(suggestion.studentName, fontWeight = FontWeight.Bold)
                                            Text("CIF: ${suggestion.cif} • ${suggestion.status.displayName}", style = MaterialTheme.typography.bodySmall)
                                        }
                                    },
                                    onClick = {
                                        studentInput = if (isCifMode) suggestion.cif else suggestion.studentName
                                        selectedStatus = if (suggestion.status == AttendanceStatus.PENDIENTE) AttendanceStatus.PRESENTE else suggestion.status
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }

                    Text(
                        text = "Estado de asistencia:",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    // Solo mostrar estados válidos (excluir Pendiente de la selección manual)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AttendanceStatus.entries.filter { it != AttendanceStatus.PENDIENTE }.forEach { status ->
                            val isSelected = status == selectedStatus
                            
                            val color = when (status) {
                                AttendanceStatus.PRESENTE -> androidx.compose.ui.graphics.Color(0xFF2E7D32)
                                AttendanceStatus.AUSENTE -> MaterialTheme.colorScheme.error
                                AttendanceStatus.TARDE -> androidx.compose.ui.graphics.Color(0xFFEF6C00)
                                else -> MaterialTheme.colorScheme.outline
                            }

                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedStatus = status },
                                label = { Text(status.displayName) },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = color,
                                    selectedLabelColor = androidx.compose.ui.graphics.Color.White,
                                    selectedLeadingIconColor = androidx.compose.ui.graphics.Color.White
                                )
                            )
                        }
                    }

                    Button(
                        onClick = {
                            viewModel.registerAttendance(studentInput, selectedStatus ?: AttendanceStatus.PRESENTE, isCifMode)
                            studentInput = "" 
                            selectedStatus = AttendanceStatus.PRESENTE
                            expanded = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = studentInput.isNotBlank() && attendanceList.any { 
                            if(isCifMode) it.cif == studentInput else it.studentName.equals(studentInput, ignoreCase = true) 
                        },
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Actualizar Asistencia")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Mensajes
            AnimatedVisibility(
                visible = snackbarMessage != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                snackbarMessage?.let { msg ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (msg.contains("ℹ️") || msg.contains("❌")) 
                                MaterialTheme.colorScheme.errorContainer 
                            else MaterialTheme.colorScheme.secondaryContainer
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    ) {
                        Text(
                            text = msg,
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (msg.contains("ℹ️") || msg.contains("❌")) 
                                MaterialTheme.colorScheme.onErrorContainer 
                            else MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            // Lista
            Text(
                text = "Lista de Estudiantes",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = attendanceList,
                    key = { it.id }
                ) { attendance ->
                    StudentCard(
                        attendance = attendance,
                        onClick = {
                            studentInput = if (isCifMode) attendance.cif else attendance.studentName
                            selectedStatus = if (attendance.status == AttendanceStatus.PENDIENTE) AttendanceStatus.PRESENTE else attendance.status
                        },
                        onDelete = null
                    )
                }
            }
        }
    }
}
