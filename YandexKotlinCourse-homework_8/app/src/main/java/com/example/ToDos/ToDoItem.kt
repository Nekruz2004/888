package com.example.ToDos

import androidx.compose.ui.graphics.Color
import com.example.ToDos.TodoItem.Importance
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.UUID

data class TodoItem(
    val text: String,
    val importance: Importance,
    val uid: String = UUID.randomUUID().toString(),
    val color: Color = Color.White,
    val deadline: LocalDateTime? = null,
    val isDone: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val changedAt: Long = System.currentTimeMillis(),
    val lastUpdatedBy: String = "android-device"
) {
    enum class Importance {
        LOW,
        USUAL,
        HIGH;

        fun toServerImportance(): String = when (this) {
            LOW -> "low"
            USUAL -> "basic"
            HIGH -> "important"
        }

        companion object {
            fun fromServerImportance(importance: String): Importance = when (importance) {
                "low" -> LOW
                "basic" -> USUAL
                "important" -> HIGH
                else -> USUAL
            }
        }
    }
}