package com.things3.android.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.things3.android.data.model.Tag
import com.things3.android.data.model.ToDo

@Composable
fun TaskItem(
    todo: ToDo,
    onTaskClick: () -> Unit,
    onCheck: () -> Unit = {},
    tags: List<Tag> = emptyList()
) {
    val isCompleted = todo.status == "completed"
    val dueDate = todo.dueDate
    val isDueToday = dueDate != null && dueDate <= System.currentTimeMillis() + 86400000

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 16.dp)
            .clickable { onTaskClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = isCompleted,
            onCheckedChange = { onCheck() },
            colors = CheckboxDefaults.colors(
                uncheckedColor = Color(0xFFD1D1D6),
                checkedColor = Color(0xFF34C759)
            )
        )

        Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
            Text(
                text = todo.title,
                style = MaterialTheme.typography.bodyLarge,
                color = if (isCompleted) Color(0xFF8E8E93) else Color(0xFF000000),
                textDecoration = if (isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                modifier = Modifier.alpha(if (isCompleted) 0.5f else 1f)
            )

            if (!todo.notes.isNullOrEmpty()) {
                Text(
                    text = todo.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF8E8E93),
                    maxLines = 1,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (dueDate != null) {
                    IconButton(onClick = {}) {
                        Icon(
                            imageVector = Icons.Default.Event,
                            contentDescription = "Due date",
                            tint = if (isDueToday) Color(0xFFFF3B30) else Color(0xFF8E8E93)
                        )
                    }
                    Text(
                        text = formatDate(dueDate),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isDueToday) Color(0xFFFF3B30) else Color(0xFF8E8E93),
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
                if (tags.isNotEmpty()) {
                    Text(
                        text = tags.joinToString(", ") { it.title },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF0A84FF),
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
        }
    }
}

private fun formatDate(millis: Long): String {
    val date = java.util.Date(millis)
    return java.text.SimpleDateFormat("MMM d", java.util.Locale.getDefault()).format(date)
}
