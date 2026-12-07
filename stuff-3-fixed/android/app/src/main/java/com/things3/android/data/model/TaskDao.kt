package com.things3.android.data.model

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface ToDoDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(todo: ToDo): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(todos: List<ToDo>)

    @Update
    suspend fun update(todo: ToDo): Int

    @Delete
    suspend fun delete(todo: ToDo)

    @Query("DELETE FROM to_dos WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM to_dos WHERE id = :id")
    suspend fun getById(id: String): ToDo?

    @Query("""
        SELECT * FROM to_dos 
        WHERE status = 'open' 
        AND (project_id IS NULL OR project_id = '')
        ORDER BY sort_position ASC, created_at DESC
    """)
    suspend fun getInbox(): List<ToDo>

    @Query("""
        SELECT * FROM to_dos 
        WHERE status = 'open' 
        AND when_type = 'today'
        ORDER BY sort_position ASC, due_date ASC
    """)
    suspend fun getToday(): List<ToDo>

    @Query("""
        SELECT * FROM to_dos 
        WHERE status = 'open' 
        AND when_type IN ('tomorrow', 'date')
        AND (due_date IS NOT NULL OR start_date IS NOT NULL)
        ORDER BY due_date ASC, start_date ASC
    """)
    suspend fun getUpcoming(): List<ToDo>

    @Query("""
        SELECT * FROM to_dos 
        WHERE status = 'open' 
        AND when_type = 'someday'
        ORDER BY sort_position ASC, created_at DESC
    """)
    suspend fun getSomeday(): List<ToDo>

    @Query("""
        SELECT * FROM to_dos 
        WHERE status = 'completed'
        ORDER BY completed_at DESC
    """)
    suspend fun getLogbook(): List<ToDo>

    @Query("""
        SELECT * FROM to_dos 
        WHERE status = 'open' 
        AND project_id IS NOT NULL
        ORDER BY project_id, sort_position ASC
    """)
    suspend fun getAllProjectToDos(): List<ToDo>

    @Query("""
        SELECT * FROM to_dos 
        WHERE status = 'open' 
        AND area_id IS NOT NULL
        ORDER BY sort_position ASC
    """)
    suspend fun getAllAreaToDos(): List<ToDo>

    @Query("""
        SELECT * FROM to_dos 
        WHERE status = 'open' 
        AND when_type IN ('today', 'tomorrow', 'date')
        AND due_date IS NOT NULL
        ORDER BY due_date ASC
    """)
    suspend fun getAllDue(): List<ToDo>

    @Query("""
        SELECT * FROM to_dos 
        WHERE status = 'open'
        AND (project_id IS NULL OR project_id = '')
        AND title LIKE '%' || :query || '%'
        ORDER BY sort_position ASC
    """)
    suspend fun searchInbox(query: String): List<ToDo>

    @Query("""
        SELECT * FROM to_dos 
        WHERE status = 'open'
        AND title LIKE '%' || :query || '%'
        ORDER BY sort_position ASC
    """)
    suspend fun searchAll(query: String): List<ToDo>
}

@Dao
interface ProjectDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(project: Project): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(projects: List<Project>)

    @Update
    suspend fun update(project: Project): Int

    @Delete
    suspend fun delete(project: Project)

    @Query("DELETE FROM projects WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM projects WHERE is_cancelled = 0 ORDER BY title ASC")
    suspend fun getAll(): List<Project>

    @Query("SELECT * FROM projects WHERE id = :id")
    suspend fun getById(id: String): Project?

    @Query("""
        SELECT p.*, COUNT(t.id) as task_count
        FROM projects p
        LEFT JOIN to_dos t ON t.project_id = p.id AND t.status = 'open'
        WHERE p.id = :id
        GROUP BY p.id
    """)
    suspend fun getProjectWithTaskCount(id: String): ProjectWithCount?

    data class ProjectWithCount(
        @ColumnInfo(name = "id") val id: String,
        @ColumnInfo(name = "area_id") val areaId: String?,
        @ColumnInfo(name = "title") val title: String,
        @ColumnInfo(name = "notes") val notes: String?,
        @ColumnInfo(name = "color") val color: Int,
        @ColumnInfo(name = "is_cancelled") val isCancelled: Boolean,
        @ColumnInfo(name = "completed_at") val completedAt: Long?,
        @ColumnInfo(name = "created_at") val createdAt: Long,
        @ColumnInfo(name = "updated_at") val updatedAt: Long,
        @ColumnInfo(name = "task_count") val taskCount: Int
    )
}

@Dao
interface AreaDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(area: Area): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(areas: List<Area>)

    @Update
    suspend fun update(area: Area): Int

    @Delete
    suspend fun delete(area: Area)

    @Query("DELETE FROM areas WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM areas ORDER BY title ASC")
    suspend fun getAll(): List<Area>

    @Query("SELECT * FROM areas WHERE id = :id")
    suspend fun getById(id: String): Area?
}

@Dao
interface TagDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(tag: Tag): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tags: List<Tag>)

    @Update
    suspend fun update(tag: Tag): Int

    @Delete
    suspend fun delete(tag: Tag)

    @Query("DELETE FROM tags WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM tags ORDER BY title ASC")
    suspend fun getAll(): List<Tag>

    @Query("SELECT * FROM tags WHERE id = :id")
    suspend fun getById(id: String): Tag?

    @Query("""
        SELECT t.* FROM tags t
        INNER JOIN todo_tags tt ON tt.tag_id = t.id
        WHERE tt.todo_id = :todoId
    """)
    suspend fun getTagsForTodo(todoId: String): List<Tag>

    @Query("""
        SELECT t.* FROM tags t
        INNER JOIN todo_tags tt ON tt.tag_id = t.id
        WHERE tt.todo_id IN (:todoIds)
    """)
    suspend fun getTagsForTodos(todoIds: List<String>): List<Tag>
}

@Dao
interface TodoTagDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tags: List<TodoTag>)

    @Delete
    suspend fun delete(todoTag: TodoTag)

    @Query("DELETE FROM todo_tags WHERE todo_id = :todoId")
    suspend fun deleteForTodo(todoId: String)
}

@Dao
interface ChecklistItemDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ChecklistItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ChecklistItem>)

    @Update
    suspend fun update(item: ChecklistItem): Int

    @Delete
    suspend fun delete(item: ChecklistItem)

    @Query("DELETE FROM checklist_items WHERE todo_id = :todoId")
    suspend fun deleteForTodo(todoId: String)

    @Query("SELECT * FROM checklist_items WHERE todo_id = :todoId ORDER BY sort_position ASC")
    suspend fun getForTodo(todoId: String): List<ChecklistItem>
}
