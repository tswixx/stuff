package com.things3.android.data.repository

import com.things3.android.data.model.*
import android.app.Application
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob

class TaskRepository(private val app: Application) {

    private val db = AppDatabase.getDatabase(app.applicationContext)
    private val todoDao = db.toDoDao()
    private val projectDao = db.projectDao()
    private val areaDao = db.areaDao()
    private val tagDao = db.tagDao()
    private val todoTagDao = db.todoTagDao()
    private val checklistDao = db.checklistItemDao()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    // --- ToDos ---

    suspend fun insertTodo(todo: ToDo) = todoDao.insert(todo)

    suspend fun updateTodo(todo: ToDo) = todoDao.update(todo)

    suspend fun deleteTodo(id: String) {
        todoDao.deleteById(id)
        todoTagDao.deleteForTodo(id)
        checklistDao.deleteForTodo(id)
    }

    suspend fun getTodoById(id: String): ToDo? = todoDao.getById(id)

    suspend fun getInbox(): List<ToDo> = todoDao.getInbox()

    suspend fun getToday(): List<ToDo> = todoDao.getToday()

    suspend fun getUpcoming(): List<ToDo> = todoDao.getUpcoming()

    suspend fun getSomeday(): List<ToDo> = todoDao.getSomeday()

    suspend fun getLogbook(): List<ToDo> = todoDao.getLogbook()

    suspend fun getAllDue(): List<ToDo> = todoDao.getAllDue()

    suspend fun searchInbox(query: String): List<ToDo> = todoDao.searchInbox(query)

    suspend fun searchAll(query: String): List<ToDo> = todoDao.searchAll(query)

    // --- Projects ---

    suspend fun insertProject(project: Project) = projectDao.insert(project)

    suspend fun updateProject(project: Project) = projectDao.update(project)

    suspend fun deleteProject(id: String) {
        val todos = todoDao.getAllProjectToDos().filter { it.projectId == id }
        for (todo in todos) {
            deleteTodo(todo.id)
        }
        projectDao.deleteById(id)
    }

    suspend fun getAllProjects(): List<Project> = projectDao.getAll()

    suspend fun getProjectById(id: String): Project? = projectDao.getById(id)

    suspend fun getProjectWithCount(id: String): ProjectDao.ProjectWithCount? =
        projectDao.getProjectWithTaskCount(id)

    // --- Areas ---

    suspend fun insertArea(area: Area) = areaDao.insert(area)

    suspend fun updateArea(area: Area) = areaDao.update(area)

    suspend fun deleteArea(id: String) {
        areaDao.deleteById(id)
    }

    suspend fun getAllAreas(): List<Area> = areaDao.getAll()

    suspend fun getAreaById(id: String): Area? = areaDao.getById(id)

    // --- Tags ---

    suspend fun insertTag(tag: Tag) = tagDao.insert(tag)

    suspend fun updateTag(tag: Tag) = tagDao.update(tag)

    suspend fun deleteTag(id: String) {
        tagDao.deleteById(id)
    }

    suspend fun getAllTags(): List<Tag> = tagDao.getAll()

    suspend fun getTagById(id: String): Tag? = tagDao.getById(id)

    suspend fun getTagsForTodo(todoId: String): List<Tag> = tagDao.getTagsForTodo(todoId)

    // --- Checklist Items ---

    suspend fun insertChecklistItem(item: ChecklistItem) = checklistDao.insert(item)

    suspend fun updateChecklistItem(item: ChecklistItem) = checklistDao.update(item)

    suspend fun deleteChecklistItemForTodo(todoId: String) = checklistDao.deleteForTodo(todoId)

    suspend fun getChecklistItemsForTodo(todoId: String): List<ChecklistItem> =
        checklistDao.getForTodo(todoId)

    // --- Reminders ---

    fun scheduleReminder(context: Context, todo: ToDo) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = "com.things3.android.REMINDER"
            putExtra("todo_id", todo.id)
            putExtra("todo_title", todo.title)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            todo.id.hashCode(),
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val time = todo.reminderTime ?: return
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, pendingIntent)
    }

    fun cancelReminder(context: Context, todoId: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = "com.things3.android.REMINDER"
            putExtra("todo_id", todoId)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            todoId.hashCode(),
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        alarmManager.cancel(pendingIntent)
    }
}
