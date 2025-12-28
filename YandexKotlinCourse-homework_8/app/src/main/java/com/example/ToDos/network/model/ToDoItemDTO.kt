package com.example.ToDos.network

import androidx.compose.ui.graphics.toArgb
import com.example.ToDos.TodoItem
import androidx.compose.ui.graphics.Color as ComposeColor
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset

@JsonClass(generateAdapter = true)
data class TodoItemResponse(
    @Json(name = "id") val id: String,
    @Json(name = "text") val text: String,
    @Json(name = "importance") val importance: String,
    @Json(name = "deadline") val deadline: Long? = null,
    @Json(name = "done") val done: Boolean,
    @Json(name = "color") val color: String? = null,
    @Json(name = "created_at") val createdAt: Long,
    @Json(name = "changed_at") val changedAt: Long,
    @Json(name = "last_updated_by") val lastUpdatedBy: String
)

@JsonClass(generateAdapter = true)
data class TodoListResponse(
    @Json(name = "status") val status: String,
    @Json(name = "list") val list: List<TodoItemResponse>,
    @Json(name = "revision") val revision: Int
)

@JsonClass(generateAdapter = true)
data class TodoElementResponse(
    @Json(name = "status") val status: String,
    @Json(name = "element") val element: TodoItemResponse,
    @Json(name = "revision") val revision: Int
)


@JsonClass(generateAdapter = true)
data class TodoItemElementRequest(
    @Json(name = "element") val element: TodoItemRequest
)


@JsonClass(generateAdapter = true)
data class TodoItemUpdateRequest(
    @Json(name = "element") val element: TodoItemRequest
)


@JsonClass(generateAdapter = true)
data class TodoItemRequest(
    @Json(name = "id") val id: String,
    @Json(name = "text") val text: String,
    @Json(name = "importance") val importance: String,
    @Json(name = "deadline") val deadline: Long? = null,
    @Json(name = "done") val done: Boolean,
    @Json(name = "color") val color: String? = null,
    @Json(name = "last_updated_by") val lastUpdatedBy: String = "android-device",
    @Json(name = "changed_at") val changedAt: Long = System.currentTimeMillis() / 1000,
    @Json(name = "created_at") val createdAt: Long = System.currentTimeMillis() / 1000
)


@JsonClass(generateAdapter = true)
data class TodoListRequest(
    @Json(name = "list") val list: List<TodoItemRequest>
)

fun TodoItem.toTodoItemRequest(): TodoItemRequest {
    val hexColor = if (color != null && color != ComposeColor.White) {
        String.format("#%06X", 0xFFFFFF and color.toArgb())
    } else {
        "#FFFFFF"
    }

    val deadlineSeconds = deadline?.toEpochSecond(ZoneOffset.UTC)

    return TodoItemRequest(
        id = uid,
        text = text,
        importance = importance.toServerImportance(),
        deadline = deadlineSeconds,
        done = isDone,
        color = hexColor,
        lastUpdatedBy = lastUpdatedBy,
        changedAt = changedAt / 1000,
        createdAt = createdAt / 1000
    )
}

fun TodoItem.toTodoItemElementRequest(): TodoItemElementRequest {
    return TodoItemElementRequest(element = this.toTodoItemRequest())
}

fun TodoItem.toTodoItemUpdateRequest(): TodoItemUpdateRequest {
    return TodoItemUpdateRequest(element = this.toTodoItemRequest())
}

fun TodoItemResponse.toTodoItem(): TodoItem {
    val deadline = deadline?.let {
        LocalDateTime.ofInstant(Instant.ofEpochSecond(it), ZoneId.systemDefault())
    }

    val color = if (!color.isNullOrBlank() && color != "#FFFFFF") {
        try {
            ComposeColor(android.graphics.Color.parseColor(color))
        } catch (e: Exception) {
            ComposeColor.White
        }
    } else {
        ComposeColor.White
    }

    return TodoItem(
        uid = id,
        text = text,
        importance = TodoItem.Importance.fromServerImportance(importance),
        deadline = deadline,
        isDone = done,
        color = color,
        createdAt = createdAt * 1000,
        changedAt = changedAt * 1000,
        lastUpdatedBy = lastUpdatedBy
    )
}

fun List<TodoItem>.toTodoListRequest(): TodoListRequest {
    return TodoListRequest(
        list = this.map { it.toTodoItemRequest() }
    )
}

fun List<TodoItemResponse>.toTodoItems(): List<TodoItem> {
    return this.map { it.toTodoItem() }
}