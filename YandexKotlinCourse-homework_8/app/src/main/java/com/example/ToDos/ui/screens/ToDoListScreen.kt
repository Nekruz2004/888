package com.example.ToDos.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ToDos.TodoItem
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoListScreen(
    todoItems: List<TodoItem>,
    onItemClick: (TodoItem) -> Unit,
    onAddNewItem: () -> Unit,
    onDeleteItem: (String) -> Unit,
    onChangeStatusItem: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Мои дела") },
                actions = {
                    IconButton(onClick = onAddNewItem) {
                        Icon(Icons.Default.Add, contentDescription = "Добавить дело")
                    }
                },
                modifier = Modifier.drawBehind {
                    drawLine(
                        color = ComposeColor(0xFF2A4A2A),
                        start = Offset(0f, size.height),
                        end = Offset(size.width, size.height),
                        strokeWidth = 1.dp.toPx()
                    )
                }
            )
        }
    ) { paddingValues ->
        if (todoItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Список дел пуст\nНажмите + чтобы добавить",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                items(
                    items = todoItems,
                    key = { it.uid }
                ) { todoItem ->
                    TodoListItem(
                        todoItem = todoItem,
                        onItemClick = { onItemClick(todoItem) },
                        onDelete = {
                            onDeleteItem(todoItem.uid)
                        },
                        modifier = Modifier.padding(8.dp),
                        onChangeStatus = { onChangeStatusItem(todoItem.uid) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoListItem(
    todoItem: TodoItem,
    onItemClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    onChangeStatus: () -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                // Немедленно вызываем onDelete
                onDelete()
                true
            } else if (value == SwipeToDismissBoxValue.StartToEnd) {
                // Немедленно вызываем изменение статуса
                onChangeStatus()
                true
            } else {
                false
            }
        }
    )

    // Сбросить состояние свайпа после удаления
    LaunchedEffect(dismissState.currentValue) {
        if (dismissState.currentValue == SwipeToDismissBoxValue.EndToStart ||
            dismissState.currentValue == SwipeToDismissBoxValue.StartToEnd) {
            dismissState.reset()
        }
    }

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            // Можно оставить пустым или добавить фон для свайпа
        },
        content = {
            Card(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                elevation = CardDefaults.cardElevation(2.dp),
                onClick = onItemClick,
                colors = CardDefaults.cardColors(
                    containerColor = todoItem.color
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = todoItem.text.ifEmpty { "Без названия" },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2,
                        color = getContrastColor(todoItem.color)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text(
                                modifier = Modifier.padding(bottom = 4.dp),
                                text = if (todoItem.isDone) "✅ Выполнено" else "⏳ В процессе",
                                fontSize = 16.sp,
                                style = MaterialTheme.typography.labelSmall,
                                color = getContrastColor(todoItem.color)
                            )
                            Text(
                                text = "Важность ${getPriorityShortText(todoItem.importance)}",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 14.sp,
                                color = getContrastColor(todoItem.color)
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            todoItem.deadline?.let { deadline ->
                                Text(
                                    modifier = Modifier.padding(bottom = 4.dp),
                                    text = formatDate(deadline),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 14.sp,
                                    color = getContrastColor(todoItem.color)
                                )
                            } ?: Text(
                                text = "Нет дедлайна",
                                style = MaterialTheme.typography.labelSmall,
                                color = getContrastColor(todoItem.color),
                                fontSize = 14.sp,
                                textAlign = TextAlign.Center
                            )
                        }

                        IconButton(
                            onClick = onDelete
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Удалить",
                                tint = getContrastColor(todoItem.color),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }
        }
    )
}

private fun getPriorityShortText(importance: TodoItem.Importance): String {
    return when (importance) {
        TodoItem.Importance.LOW -> "Низкая"
        TodoItem.Importance.USUAL -> "Обычная"
        TodoItem.Importance.HIGH -> "Высокая"
    }
}

private fun formatDate(dateTime: LocalDateTime): String {
    val formatter = DateTimeFormatter.ofPattern("dd.MM.yy")
    return dateTime.format(formatter)
}

private fun getContrastColor(backgroundColor: ComposeColor): ComposeColor {
    val luminance = 0.299 * backgroundColor.red + 0.587 * backgroundColor.green + 0.114 * backgroundColor.blue
    return if (luminance > 0.5) ComposeColor.Black else ComposeColor.White
}