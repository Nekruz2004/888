package com.example.ToDos.repository

import com.example.ToDos.FileStorage
import com.example.ToDos.TodoItem
import com.example.ToDos.network.BackendService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch


class TodoRepository(
    private val fileStorage: FileStorage,
    private val backendService: BackendService
) {
    private val ioScope = CoroutineScope(Dispatchers.IO)

    val itemsFlow: StateFlow<List<TodoItem>> = fileStorage.itemsFlow

    suspend fun syncLocalToServer() {
        try {
            val localItems = fileStorage.itemsFlow.value
            val result = backendService.syncLocalToServer(localItems)

            if (result.isSuccess) {
                val mergedItems = result.getOrThrow()
                fileStorage.replaceAll(mergedItems)
            } else {
                println("Sync failed: ${result.exceptionOrNull()?.message}")
            }
        } catch (e: Exception) {
            println("Sync failed with exception: ${e.message}")
        }
    }


    fun getItem(uid: String): TodoItem? = fileStorage.getItem(uid)

    fun addItem(item: TodoItem) {
        fileStorage.add(item)
        ioScope.launch {
            try {
                val result = backendService.addItem(item)
                if (result.isSuccess) {
                    val serverItem = result.getOrThrow()
                    fileStorage.update(serverItem)
                } else {
                    println("Failed to add item to server: ${result.exceptionOrNull()?.message}")
                }
            } catch (e: Exception) {
                println("Network error while adding item: ${e.message}")
            }
        }
    }

    fun updateItem(item: TodoItem) {
        fileStorage.update(item)
        ioScope.launch {
            try {
                val result = backendService.updateItem(item)
                if (result.isSuccess) {
                    val serverItem = result.getOrThrow()
                    fileStorage.update(serverItem)
                } else {
                    println("Failed to update item on server: ${result.exceptionOrNull()?.message}")
                }
            } catch (e: Exception) {
                println("Network error while updating item: ${e.message}")
            }
        }
    }

    fun deleteItem(uid: String) {
        val item = fileStorage.getItem(uid)
        if (item != null) {
            fileStorage.remove(uid)
            ioScope.launch {
                try {
                    val result = backendService.deleteItem(uid)
                    if (!result.isSuccess) {
                        println("Failed to delete item on server: ${result.exceptionOrNull()?.message}")
                    }
                } catch (e: Exception) {
                    println("Network error while deleting item: ${e.message}")
                }
            }
        }
    }

    fun toggleStatus(uid: String) {
        val item = fileStorage.getItem(uid)
        if (item != null) {
            val updatedItem = item.copy(
                isDone = !item.isDone,
                changedAt = System.currentTimeMillis()
            )
            fileStorage.update(updatedItem)

            ioScope.launch {
                try {
                    val result = backendService.updateItem(updatedItem)
                    if (result.isSuccess) {
                        val serverItem = result.getOrThrow()
                        fileStorage.update(serverItem)
                    } else {
                        println("Failed to update status on server: ${result.exceptionOrNull()?.message}")
                    }
                } catch (e: Exception) {
                    println("Network error while toggling status: ${e.message}")
                }
            }
        }
    }
}