package com.example.ToDos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.example.ToDos.navigation.todoNavigationGraph
import com.example.ToDos.repository.TodoRepository
import com.example.ToDos.network.TodoApiService
import com.example.ToDos.network.BackendService
import com.example.ToDos.ui.theme.ToDosTheme
import java.io.File
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val filesDir = this.filesDir
        val storageFile = File(filesDir, "todo_items.json")
        val fileStorage = FileStorage(storageFile)

        val BASE_URL = "https://hive.mrdekk.ru/todo/"
        val BEARER_TOKEN = "5a76e4bb-f0c1-42f0-9ce9-d66c1d3fff3a"

        val apiService = TodoApiService(BASE_URL, BEARER_TOKEN)
        val backend = BackendService(apiService)
        val repository = TodoRepository(fileStorage, backend)

        lifecycleScope.launch {
            try {
                repository.syncLocalToServer()
            } catch (e: Exception) {
                println("Initial sync failed: ${e.message}")
            }
        }

        setContent {
            ToDosTheme {
                val todoItems by repository.itemsFlow.collectAsState()


                val navController = rememberNavController()
                NavHost(
                    navController = navController,
                    startDestination = "todo_list"
                ) {
                    todoNavigationGraph(
                        navController = navController,
                        repository = repository,
                        todoItems = todoItems
                    )
                }
            }
        }
    }
}