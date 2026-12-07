package com.things3.android.ui.screens

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import com.things3.android.R
import com.things3.android.data.model.ToDo
import com.things3.android.data.repository.TaskRepository
import com.things3.android.ui.components.TaskItem
import com.things3.android.ui.theme.ThingsTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun MainNavigation() {
    val context = LocalContext.current
    val repository = remember(context) {
        TaskRepository(context.applicationContext as Application)
    }

    var selectedTab by remember { mutableIntStateOf(0) }

    val tabs = listOf(
        TabItem(0, R.string.tab_inbox, R.drawable.ic_inbox, Color(0xFF0A84FF)),
        TabItem(1, R.string.tab_today, R.drawable.ic_today, Color(0xFF0A84FF)),
        TabItem(2, R.string.tab_upcoming, R.drawable.ic_upcoming, Color(0xFF0A84FF)),
        TabItem(3, R.string.tab_someday, R.drawable.ic_someday, Color(0xFF8E8E93)),
        TabItem(4, R.string.tab_logbook, R.drawable.ic_logbook, Color(0xFF34C759))
    )

    ThingsTheme {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    tabs.forEachIndexed { index, tab ->
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    imageVector = ImageVector.vectorResource(id = tab.iconRes),
                                    contentDescription = stringResource(tab.labelRes),
                                    modifier = Modifier.size(24.dp)
                                )
                            },
                            label = { Text(stringResource(tab.labelRes)) },
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = tab.color,
                                selectedTextColor = tab.color,
                                unselectedIconColor = Color(0xFF8E8E93),
                                unselectedTextColor = Color(0xFF8E8E93)
                            )
                        )
                    }
                }
            }
        ) { padding ->
            when (selectedTab) {
                0 -> InboxScreen(repository, Modifier.padding(padding))
                1 -> TodayScreen(repository, Modifier.padding(padding))
                2 -> UpcomingScreen(repository, Modifier.padding(padding))
                3 -> SomedayScreen(repository, Modifier.padding(padding))
                4 -> LogbookScreen(repository, Modifier.padding(padding))
            }
        }
    }
}

private data class TabItem(
    val index: Int,
    val labelRes: Int,
    val iconRes: Int,
    val color: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InboxScreen(repository: TaskRepository, modifier: Modifier = Modifier) {
    var todos by remember { mutableStateOf(emptyList<ToDo>()) }
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isLoading = true
        todos = withContext(Dispatchers.IO) {
            repository.getInbox()
        }
        isLoading = false
    }

    Column(modifier = modifier) {
        TopAppBar(
            title = { Text("Inbox") },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color(0xFF0A84FF),
                titleContentColor = Color.White
            ),
            actions = {
                IconButton(onClick = {
                    // Navigate to add task
                }) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add to-do",
                        tint = Color.White
                    )
                }
            }
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text("Inbox", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(16.dp))
        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        } else if (todos.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(40.dp))
                Text("Your Inbox is empty.", style = MaterialTheme.typography.bodyLarge)
                Text(
                    "Tap the + button to add your first to-do.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF8E8E93)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp)
            ) {
                items(todos, key = { it.id }) { todo ->
                    TaskItem(
                        todo = todo,
                        onTaskClick = {
                            // Navigate to detail
                        }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(repository: TaskRepository, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        TopAppBar(
            title = { Text("Today") },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color(0xFF0A84FF),
                titleContentColor = Color.White
            )
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text("Today", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(16.dp))
        Text("Nothing due today. Enjoy your day!", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(16.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpcomingScreen(repository: TaskRepository, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        TopAppBar(
            title = { Text("Upcoming") },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color(0xFF0A84FF),
                titleContentColor = Color.White
            )
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text("Upcoming", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(16.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SomedayScreen(repository: TaskRepository, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        TopAppBar(
            title = { Text("Someday") },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color(0xFF8E8E93),
                titleContentColor = Color.White
            )
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text("Someday", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(16.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogbookScreen(repository: TaskRepository, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        TopAppBar(
            title = { Text("Logbook") },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color(0xFF34C759),
                titleContentColor = Color.White
            )
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text("Logbook", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(16.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectsScreen(repository: TaskRepository, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        TopAppBar(
            title = { Text("Projects") },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color(0xFF0A84FF),
                titleContentColor = Color.White
            )
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text("Projects", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(16.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AreasScreen(repository: TaskRepository, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        TopAppBar(
            title = { Text("Areas") },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color(0xFF8E8E93),
                titleContentColor = Color.White
            )
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text("Areas", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(16.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TagsScreen(repository: TaskRepository, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        TopAppBar(
            title = { Text("Tags") },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color(0xFF8E8E93),
                titleContentColor = Color.White
            )
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text("Tags", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(16.dp))
    }
}
