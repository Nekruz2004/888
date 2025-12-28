package com.example.ToDos.ui.screens



import ItemTextField
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ToDos.TodoItem
import com.example.ToDos.ui.components.ColorSelection
import com.example.ToDos.ui.components.ImportancePicker
import com.example.ToDos.ui.components.SimpleButton
import com.example.ToDos.ui.components.colorPalette
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.Date
import java.util.Locale
import java.util.UUID

private fun formatDate(timestamp: Long): String {
    val date = Date(timestamp)
    val formatter = SimpleDateFormat("dd MMMM yyyy", Locale("ru"))
    return formatter.format(date)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoEditScreen(todoItem: TodoItem?,
                   onSaveTodo: (TodoItem) -> Unit,
                   onBack: () -> Unit,
                   modifier: Modifier = Modifier) {
    var todoText by remember { mutableStateOf(todoItem?.text ?: "") }
    var showDatePicker by remember { mutableStateOf(false) }
    var selectedDate by remember {
        mutableStateOf<Long?>(
            todoItem?.deadline?.toEpochSecond(ZoneOffset.UTC)?.times(1000)
        )
    }
    val datePickerState = rememberDatePickerState()
    var isCompleted by remember { mutableStateOf(todoItem?.isDone ?: false) }
    var selectedColor by remember { mutableStateOf(todoItem?.color ?: colorPalette[0].color) }
    var selectedPriority by remember { mutableStateOf(todoItem?.importance ?: TodoItem.Importance.USUAL) }


    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (todoItem == null) "Новое дело" else "Редактирование") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val itemToSave = TodoItem(
                            text = todoText,
                            importance = selectedPriority,
                            uid = todoItem?.uid ?: UUID.randomUUID().toString(),
                            color = selectedColor,
                            deadline = selectedDate?.let {
                                Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDateTime()
                            },
                            isDone = isCompleted
                        )
                        onSaveTodo(itemToSave)
                    }) {
                        Icon(Icons.Default.Check, contentDescription = "Сохранить")
                    }
                },
                modifier = Modifier.drawBehind {
                    drawLine(
                        color = Color(0xFF2A4A2A),
                        start = Offset(0f, size.height),
                        end = Offset(size.width, size.height),
                        strokeWidth = 1.dp.toPx()
                    )
                }
            )
        }
    ) { paddingValues ->
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        ItemTextField(
            text = todoText,
            onTextChanged = { newText ->
                todoText = newText
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        SimpleButton(
            text = "Выбрать дату",
            onClick = { showDatePicker = true },
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (selectedDate != null) {
                "Дедлайн: ${formatDate(selectedDate!!)}"
            } else {
                "Дедлайн не установлен"
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = isCompleted,
                onCheckedChange = { checked ->
                    isCompleted = checked
                    if(checked)
                        selectedColor = Color.Gray
                },
                enabled = true
            )

            Text(
                text = "Дело сделано",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        ColorSelection(
            selectedColor = selectedColor,
            onColorSelected = { color -> selectedColor = color }
        )

        Spacer(modifier = Modifier.height(16.dp))

        ImportancePicker(
            selectedPriority = selectedPriority,
            onPrioritySelected = { priority -> selectedPriority = priority }
        )
        }
    }
    if (showDatePicker) {
        DatePickerDialog(onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    selectedDate = datePickerState.selectedDateMillis
                    showDatePicker = false
                }) {
                    Text("OK")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
