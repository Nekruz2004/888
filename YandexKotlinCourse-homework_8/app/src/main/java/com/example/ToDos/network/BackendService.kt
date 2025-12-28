package com.example.ToDos.network

import com.example.ToDos.TodoItem
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class BackendService(private val apiService: TodoApiService) {
    private var currentRevision: Int? = null
    private val revisionMutex = Mutex()

    suspend fun getCurrentRevision(): Int? {
        return revisionMutex.withLock { currentRevision }
    }

    private suspend fun updateRevision(newRevision: Int) {
        revisionMutex.withLock {
            currentRevision = newRevision
            println("📝 Обновлена ревизия: $newRevision")
        }
    }

    suspend fun initializeRevision(): Result<Int> {
        return try {
            val result = apiService.getTodoList()
            if (result.isSuccess) {
                val response = result.getOrThrow()
                updateRevision(response.revision)
                Result.success(response.revision)
            } else {
                Result.failure(result.exceptionOrNull()!!)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun syncLocalToServer(localItems: List<TodoItem>): Result<List<TodoItem>> {
        return try {
            val serverResult = apiService.getTodoList()

            if (serverResult.isSuccess) {
                val serverResponse = serverResult.getOrThrow()
                updateRevision(serverResponse.revision)

                val request = localItems.toTodoListRequest()

                val updateResult = apiService.updateTodoList(serverResponse.revision, request)

                if (updateResult.isSuccess) {
                    val updateResponse = updateResult.getOrThrow()
                    updateRevision(updateResponse.revision)
                    val mergedItems = updateResponse.list.toTodoItems()
                    Result.success(mergedItems)
                } else {
                    Result.failure(updateResult.exceptionOrNull()!!)
                }
            } else {
                Result.failure(serverResult.exceptionOrNull()!!)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    suspend fun addItem(item: TodoItem): Result<TodoItem> {
        return try {
            var revision = getCurrentRevision()
            if (revision == null) {
                val initResult = initializeRevision()
                if (initResult.isFailure) {
                    return Result.failure(initResult.exceptionOrNull()!!)
                }
                revision = initResult.getOrThrow()
            }

            val request = item.toTodoItemElementRequest()


            val result = apiService.addTodoItem(revision, request)

            if (result.isSuccess) {
                val response = result.getOrThrow()
                updateRevision(response.revision)
                Result.success(response.element.toTodoItem())
            } else {
                Result.failure(result.exceptionOrNull()!!)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateItem(item: TodoItem): Result<TodoItem> {
        return try {
            val revision = getCurrentRevision() ?: return Result.failure(Exception("No revision available"))

            val request = item.toTodoItemUpdateRequest()
            val result = apiService.updateTodoItem(item.uid, revision, request)

            if (result.isSuccess) {
                val response = result.getOrThrow()
                updateRevision(response.revision)
                Result.success(response.element.toTodoItem())
            } else {
                Result.failure(result.exceptionOrNull()!!)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteItem(itemId: String): Result<TodoItem> {
        return try {
            val revision = getCurrentRevision() ?: return Result.failure(Exception("No revision available"))

            val result = apiService.deleteTodoItem(itemId, revision)

            if (result.isSuccess) {
                val response = result.getOrThrow()
                updateRevision(response.revision)
                Result.success(response.element.toTodoItem())
            } else {
                Result.failure(result.exceptionOrNull()!!)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}