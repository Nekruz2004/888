// File: com/example/ToDos/FileStorage.kt
package com.example.ToDos

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import java.io.File
import java.time.LocalDateTime

class FileStorage(private val storageFile: File) {

    private val logger: Logger = LoggerFactory.getLogger(FileStorage::class.java)

    private val _items = mutableListOf<TodoItem>()
    private val _itemsFlow = MutableStateFlow<List<TodoItem>>(emptyList())

    val itemsFlow: StateFlow<List<TodoItem>> = _itemsFlow.asStateFlow()

    init {
        loadFromFile()
    }

    fun getItem(uid: String): TodoItem? {
        return _items.find { it.uid == uid }
    }

    fun add(item: TodoItem) {
        logger.info("Добавление задачи: ${item.text} (UID: ${item.uid})")
        _items.add(item)
        saveAndPublish()
    }

    fun update(item: TodoItem): Boolean {
        val index = _items.indexOfFirst { it.uid == item.uid }
        if (index != -1) {
            logger.info("Обновление задачи: ${item.uid}")
            _items[index] = item
            saveAndPublish()
            return true
        }
        return false
    }

    fun remove(uid: String): Boolean {
        logger.info("Удаление задачи: $uid")
        val removed = _items.removeIf { it.uid == uid }
        if (removed) {
            saveAndPublish()
        }
        return removed
    }


    private fun removeExpiredItems() {
        val now = LocalDateTime.now()
        val expired = _items.filter { it.deadline != null && now.isAfter(it.deadline) }
        for (item in expired) {
            logger.info("Удаление просроченной задачи: ${item.uid}")
            _items.remove(item)
        }
    }

    private fun saveAndPublish() {
        //removeExpiredItems()

        val jsonItems = JSONArray()
        _items.forEach { item ->
            jsonItems.put(item.json)
        }

        storageFile.writeText(jsonItems.toString())
        logger.info("Сохранено в кэш (${storageFile.absolutePath}): ${_items.size} задач")

        _itemsFlow.value = _items.toList()
    }

    fun replaceAll(newItems: List<TodoItem>) {
        _items.clear()
        _items.addAll(newItems)
        saveAndPublish()
    }

    fun loadFromFile() {
        if (!storageFile.exists()) {
            logger.warn("Файл кэша не существует: ${storageFile.name}")
            _itemsFlow.value = emptyList()
            return
        }

        val content = storageFile.readText().trim()
        if (content.isEmpty()) {
            logger.warn("Файл кэша пуст")
            _items.clear()
            _itemsFlow.value = emptyList()
            return
        }

        try {
            val jsonArray = JSONArray(content)
            _items.clear()
            for (i in 0 until jsonArray.length()) {
                if (!jsonArray.isNull(i)) {
                    val jsonItem = jsonArray.getJSONObject(i)
                    val newItem = parse(jsonItem) // ← ваша функция
                    if (newItem != null) {
                        _items.add(newItem)
                    }
                }
            }
            logger.info("📥 Загружено из кэша: ${_items.size} задач")
            saveAndPublish()
        } catch (e: Exception) {
            logger.error("Ошибка загрузки кэша", e)
            _items.clear()
            _itemsFlow.value = emptyList()
        }
    }
}