package com.things3.android.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.things3.android.data.model.ChecklistItem
import com.things3.android.data.model.ToDo
import com.things3.android.data.repository.TaskRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailScreen(
    todoId: String,
    repository: TaskRepository,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var todo by remember { mutableStateOf<ToDo?>(null) }

    LaunchedEffect(todoId) {
        todo = repository.getTodoById(todoId)
    }

    val currentTodo = todo

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        TopAppBar(
            title = { Text(currentTodo?.title ?: "To-Do") },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            },
            actions = {
                if (currentTodo != null) {
                    IconButton(onClick = {
                        val updated = currentTodo.copy(
                            status = if (currentTodo.status == "completed") "open" else "completed"
                        )
                        todo = updated
                        scope.launch {
                            repository.updateTodo(updated)
                        }
                    }) {
                        Icon(
                            imageVector = if (currentTodo.status == "completed") {
                                Icons.Default.CheckCircle
                            } else {
                                Icons.Default.CheckCircleOutline
                            },
                            contentDescription = "Toggle completion",
                            tint = Color(0xFF34C759)
                        )
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color(0xFFF2F2F7)
            )
        )

        if (currentTodo == null) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        } else {
            TextField(
                value = currentTodo.title,
                onValueChange = { newTitle ->
                    val updated = currentTodo.copy(title = newTitle)
                    todo = updated
                    scope.launch {
                        repository.updateTodo(updated)
                    }
                },
                label = { Text("Title") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )

            TextField(
                value = currentTodo.notes ?: "",
                onValueChange = { newNotes ->
                    val updated = currentTodo.copy(notes = newNotes.ifEmpty { null })
                    todo = updated
                    scope.launch {
                        repository.updateTodo(updated)
                    }
                },
                label = { Text("Notes") },
                singleLine = false,
                maxLines = 5,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text("Checklist", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))

            var checklistItems by remember { mutableStateOf(emptyList<ChecklistItem>()) }
            LaunchedEffect(currentTodo.id) {
                checklistItems = repository.getChecklistItemsForTodo(currentTodo.id)
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                items(checklistItems, key = { it.id }) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Checkbox(
                            checked = item.isCompleted,
                            onCheckedChange = { checked ->
                                val updatedItem = item.copy(isCompleted = checked)
                                checklistItems = checklistItems.map {
                                    if (it.id == item.id) updatedItem else it
                                }
                                scope.launch {
                                    repository.updateChecklistItem(updatedItem)
                                }
                            }
                        )
                        Text(
                            text = item.title,
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 12.dp)
                        )
                    }
                    HorizontalDivider()
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = {
                        scope.launch {
                            repository.deleteTodo(currentTodo.id)
                        }
                        onBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF3B30))
                ) {
                    Text("Delete")
                }
            }
        }
    }
}
