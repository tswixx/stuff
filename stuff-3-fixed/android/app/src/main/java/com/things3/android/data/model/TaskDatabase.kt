package com.things3.android.data.model

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Junction
import androidx.room.PrimaryKey
import androidx.room.Relation
import java.util.UUID

@Entity(tableName = "areas")
data class Area(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    @ColumnInfo(name = "title") val title: String,
    @ColumnInfo(name = "color") val color: Int = 0xFF0A84FF.toInt(),
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "projects")
data class Project(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    @ColumnInfo(name = "area_id") val areaId: String? = null,
    @ColumnInfo(name = "title") val title: String,
    @ColumnInfo(name = "notes") val notes: String? = null,
    @ColumnInfo(name = "color") val color: Int = 0xFF0A84FF.toInt(),
    @ColumnInfo(name = "is_cancelled") val isCancelled: Boolean = false,
    @ColumnInfo(name = "completed_at") val completedAt: Long? = null,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tags")
data class Tag(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    @ColumnInfo(name = "title") val title: String,
    @ColumnInfo(name = "color") val color: Int = 0xFF8E8E93.toInt(),
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "to_dos",
    foreignKeys = [
        ForeignKey(
            entity = Project::class,
            parentColumns = ["id"],
            childColumns = ["project_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Area::class,
            parentColumns = ["id"],
            childColumns = ["area_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["project_id"]),
        Index(value = ["area_id"]),
        Index(value = ["status"]),
        Index(value = ["due_date"])
    ]
)
data class ToDo(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    @ColumnInfo(name = "project_id") val projectId: String? = null,
    @ColumnInfo(name = "area_id") val areaId: String? = null,
    @ColumnInfo(name = "title") val title: String,
    @ColumnInfo(name = "notes") val notes: String? = null,
    @ColumnInfo(name = "status") val status: String = "open", // open, completed, cancelled, trash
    @ColumnInfo(name = "due_date") val dueDate: Long? = null,
    @ColumnInfo(name = "start_date") val startDate: Long? = null,
    @ColumnInfo(name = "deadline") val deadline: Long? = null,
    @ColumnInfo(name = "reminder_time") val reminderTime: Long? = null,
    @ColumnInfo(name = "when_type") val whenType: String = "anytime", // today, tomorrow, evening, weekend, someday, date, anytime
    @ColumnInfo(name = "completed_at") val completedAt: Long? = null,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "sort_position") val sortPosition: Int = 0,
    @ColumnInfo(name = "is_heading") val isHeading: Boolean = false
)

@Entity(tableName = "checklist_items")
data class ChecklistItem(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    @ColumnInfo(name = "todo_id") val todoId: String,
    @ColumnInfo(name = "title") val title: String,
    @ColumnInfo(name = "is_completed") val isCompleted: Boolean = false,
    @ColumnInfo(name = "sort_position") val sortPosition: Int = 0,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "todo_tags", primaryKeys = ["todo_id", "tag_id"])
data class TodoTag(
    @ColumnInfo(name = "todo_id") val todoId: String,
    @ColumnInfo(name = "tag_id") val tagId: String
)

// Relations
data class ToDoWithTags(
    @Embedded val todo: ToDo,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = TodoTag::class,
            parentColumn = "todo_id",
            entityColumn = "tag_id"
        )
    )
    val tags: List<Tag>
)

data class ProjectWithToDos(
    @Embedded val project: Project,
    @Relation(parentColumn = "id", entityColumn = "project_id")
    val toDos: List<ToDo>
)

data class AreaWithProjects(
    @Embedded val area: Area,
    @Relation(parentColumn = "id", entityColumn = "area_id")
    val projects: List<Project>
)

data class TagWithToDos(
    @Embedded val tag: Tag,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = TodoTag::class,
            parentColumn = "tag_id",
            entityColumn = "todo_id"
        )
    )
    val toDos: List<ToDo>
)

// UI data classes
data class TaskItem(
    val id: String,
    val title: String,
    val notes: String?,
    val status: String,
    val dueDate: Long?,
    val startDate: Long?,
    val deadline: Long?,
    val reminderTime: Long?,
    val whenType: String,
    val projectId: String?,
    val areaId: String?,
    val tags: List<Tag> = emptyList(),
    val checklistItems: List<ChecklistItem> = emptyList(),
    val sortPosition: Int = 0,
    val isHeading: Boolean = false,
    val completedAt: Long? = null
)

enum class WhenType {
    TODAY, TOMORROW, EVENING, WEEKEND, SOMEDAY, DATE, ANYTIME
}

enum class TaskStatus {
    OPEN, COMPLETED, CANCELLED, TRASH
}
