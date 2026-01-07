package com.example.letsdoit_tugasbesar.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.letsdoit_tugasbesar.data.model.Task
import com.example.letsdoit_tugasbesar.data.model.TaskPriority
import com.example.letsdoit_tugasbesar.data.model.TaskStatus
import com.example.letsdoit_tugasbesar.ui.viewmodel.TaskViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTaskScreen(
    viewModel: TaskViewModel,
    taskId: String? = null,
    onNavigateBack: () -> Unit
) {
    val selectedTask by viewModel.selectedTask.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf(TaskPriority.MEDIUM) }
    var status by remember { mutableStateOf(TaskStatus.PENDING) }
    
    // Load task if editing
    LaunchedEffect(taskId) {
        if (taskId != null) {
            viewModel.getTaskById(taskId)
        }
    }
    
    // Update fields when task is loaded
    LaunchedEffect(selectedTask) {
        selectedTask?.let { task ->
            title = task.title
            description = task.description
            dueDate = task.dueDate
            priority = task.priority
            status = task.status
        }
    }
    
    // Navigate back on success
    LaunchedEffect(uiState) {
        if (uiState is com.example.letsdoit_tugasbesar.ui.viewmodel.TaskUiState.Success) {
            onNavigateBack()
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        if (taskId != null) "Edit Tugas" else "Tambah Tugas",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Judul Tugas *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = title.isBlank()
            )
            
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Deskripsi") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                maxLines = 5
            )
            
            OutlinedTextField(
                value = dueDate,
                onValueChange = { dueDate = it },
                label = { Text("Tanggal Jatuh Tempo (YYYY-MM-DD) *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("Contoh: 2024-12-31") },
                isError = dueDate.isBlank() || !isValidDate(dueDate)
            )
            
            // Priority Selection
            Column {
                Text(
                    text = "Prioritas",
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PriorityOption(
                        priority = TaskPriority.LOW,
                        selected = priority == TaskPriority.LOW,
                        onClick = { priority = TaskPriority.LOW }
                    )
                    PriorityOption(
                        priority = TaskPriority.MEDIUM,
                        selected = priority == TaskPriority.MEDIUM,
                        onClick = { priority = TaskPriority.MEDIUM }
                    )
                    PriorityOption(
                        priority = TaskPriority.HIGH,
                        selected = priority == TaskPriority.HIGH,
                        onClick = { priority = TaskPriority.HIGH }
                    )
                }
            }
            
            // Status Selection (only when editing)
            if (taskId != null) {
                Column {
                    Text(
                        text = "Status",
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusOption(
                            status = TaskStatus.PENDING,
                            selected = status == TaskStatus.PENDING,
                            onClick = { status = TaskStatus.PENDING }
                        )
                        StatusOption(
                            status = TaskStatus.COMPLETED,
                            selected = status == TaskStatus.COMPLETED,
                            onClick = { status = TaskStatus.COMPLETED }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Button(
                onClick = {
                    val task = Task(
                        id = taskId,
                        title = title,
                        description = description,
                        dueDate = dueDate,
                        priority = priority,
                        status = status
                    )
                    if (taskId != null) {
                        viewModel.updateTask(taskId, task)
                    } else {
                        viewModel.createTask(task)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = title.isNotBlank() && dueDate.isNotBlank() && isValidDate(dueDate) &&
                        uiState !is com.example.letsdoit_tugasbesar.ui.viewmodel.TaskUiState.Loading
            ) {
                if (uiState is com.example.letsdoit_tugasbesar.ui.viewmodel.TaskUiState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(
                        if (taskId != null) "Update Tugas" else "Tambah Tugas",
                        fontSize = 16.sp
                    )
                }
            }
            
            if (uiState is com.example.letsdoit_tugasbesar.ui.viewmodel.TaskUiState.Error) {
                Text(
                    text = (uiState as com.example.letsdoit_tugasbesar.ui.viewmodel.TaskUiState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun PriorityOption(
    priority: TaskPriority,
    selected: Boolean,
    onClick: () -> Unit
) {
    val color = when (priority) {
        TaskPriority.LOW -> Color(0xFF4CAF50)
        TaskPriority.MEDIUM -> Color(0xFFFF9800)
        TaskPriority.HIGH -> Color(0xFFF44336)
    }
    
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(priority.displayName) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = color.copy(alpha = 0.2f),
            selectedLabelColor = color
        )
    )
}

@Composable
fun StatusOption(
    status: TaskStatus,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(status.displayName) }
    )
}

fun isValidDate(dateString: String): Boolean {
    return try {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        format.isLenient = false
        format.parse(dateString)
        true
    } catch (e: Exception) {
        false
    }
}

