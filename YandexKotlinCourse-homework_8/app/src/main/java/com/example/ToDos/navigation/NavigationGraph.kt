package com.example.ToDos.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.ToDos.TodoItem
import com.example.ToDos.repository.TodoRepository
import com.example.ToDos.ui.screens.TodoEditScreen
import com.example.ToDos.ui.screens.TodoListScreen

fun NavGraphBuilder.todoNavigationGraph(
    navController: androidx.navigation.NavController,
    repository: TodoRepository,
    todoItems: List<TodoItem>
) {
    composable("todo_list") {
        TodoListScreen(
            todoItems = todoItems,
            onItemClick = { todoItem ->
                navController.navigate("todo_edit/${todoItem.uid}")
            },
            onAddNewItem = {
                navController.navigate("todo_edit/new")
            },
            onDeleteItem = { uid ->
                repository.deleteItem(uid)
            },
            onChangeStatusItem = { uid ->
                repository.toggleStatus(uid)
            }
        )
    }

    composable("todo_edit/new") {
        TodoEditScreen(
            todoItem = null,
            onSaveTodo = { newItem ->
                repository.addItem(newItem)
                navController.popBackStack()
            },
            onBack = { navController.popBackStack() }
        )
    }

    composable("todo_edit/{uid}") { backStackEntry ->
        val uid = backStackEntry.arguments?.getString("uid") ?: ""
        val todoItem = repository.getItem(uid)

        TodoEditScreen(
            todoItem = todoItem,
            onSaveTodo = { updatedItem ->
                repository.updateItem(updatedItem)
                navController.popBackStack()
            },
            onBack = { navController.popBackStack() }
        )
    }
}