package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.model.CourseCategory
import com.example.model.CourseStatus
import com.example.model.DeadlineType
import com.example.model.SisGrade
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "courses")
data class CourseEntity(
    @PrimaryKey val code: String,
    val title: String,
    val titleAr: String,
    val credits: Int,
    val categoryName: String,
    val statusName: String,
    val semesterLevel: Int,
    val columnIndex: Int,
    val prerequisiteCode: String?,
    val instructorNote: String = ""
) {
    val category: CourseCategory
        get() = runCatching { CourseCategory.valueOf(categoryName) }
            .getOrDefault(CourseCategory.MAJOR_CORE)

    val status: CourseStatus
        get() = runCatching { CourseStatus.valueOf(statusName) }
            .getOrDefault(CourseStatus.REMAINING)
}

@Entity(tableName = "gpa_courses")
data class GpaCourseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val courseName: String,
    val credits: Int,
    val gradeLabel: String
) {
    val grade: SisGrade
        get() = SisGrade.fromLabelSafe(gradeLabel)
}

@Entity(tableName = "deadlines")
data class DeadlineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val courseCode: String,
    val dueText: String,
    val typeName: String,
    val isCompleted: Boolean = false
) {
    val type: DeadlineType
        get() = runCatching { DeadlineType.valueOf(typeName) }
            .getOrDefault(DeadlineType.ASSIGNMENT)
}

@Entity(tableName = "book_sections")
data class BookSectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val courseCode: String,
    val content: String
)

@Dao
interface CourseDao {
    @Query("SELECT * FROM courses ORDER BY semesterLevel ASC, columnIndex ASC")
    fun observeAll(): Flow<List<CourseEntity>>

    @Query("SELECT COUNT(*) FROM courses")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<CourseEntity>)

    @Query("UPDATE courses SET statusName = :statusName WHERE code = :code")
    suspend fun updateStatus(code: String, statusName: String)

    @Query("UPDATE courses SET instructorNote = :note WHERE code = :code")
    suspend fun updateNote(code: String, note: String)
}

@Dao
interface GpaCourseDao {
    @Query("SELECT * FROM gpa_courses ORDER BY id DESC")
    fun observeAll(): Flow<List<GpaCourseEntity>>

    @Query("SELECT COUNT(*) FROM gpa_courses")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: GpaCourseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<GpaCourseEntity>)

    @Query("UPDATE gpa_courses SET gradeLabel = :gradeLabel, credits = :credits WHERE id = :id")
    suspend fun updateCourse(id: Long, gradeLabel: String, credits: Int)

    @Query("DELETE FROM gpa_courses WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface DeadlineDao {
    @Query("SELECT * FROM deadlines ORDER BY isCompleted ASC, id DESC")
    fun observeAll(): Flow<List<DeadlineEntity>>

    @Query("SELECT COUNT(*) FROM deadlines")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: DeadlineEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<DeadlineEntity>)

    @Query("UPDATE deadlines SET isCompleted = :completed WHERE id = :id")
    suspend fun setCompleted(id: Long, completed: Boolean)

    @Query("DELETE FROM deadlines WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface BookSectionDao {
    @Query("SELECT * FROM book_sections ORDER BY id ASC")
    fun observeAll(): Flow<List<BookSectionEntity>>

    @Query("SELECT COUNT(*) FROM book_sections")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: BookSectionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<BookSectionEntity>)
}

@Database(
    entities = [
        CourseEntity::class,
        GpaCourseEntity::class,
        DeadlineEntity::class,
        BookSectionEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class UniSyncDatabase : RoomDatabase() {
    abstract fun courseDao(): CourseDao
    abstract fun gpaCourseDao(): GpaCourseDao
    abstract fun deadlineDao(): DeadlineDao
    abstract fun bookSectionDao(): BookSectionDao

    companion object {
        @Volatile
        private var INSTANCE: UniSyncDatabase? = null

        fun getInstance(context: Context): UniSyncDatabase {
            return INSTANCE ?: synchronized(this) {
                val db = Room.databaseBuilder(
                    context.applicationContext,
                    UniSyncDatabase::class.java,
                    "unisync_academic.db"
                ).fallbackToDestructiveMigration()
                    .build()
                INSTANCE = db
                db
            }
        }

        suspend fun ensureSeeded(db: UniSyncDatabase) {
            if (db.courseDao().count() == 0) {
                db.courseDao().insertAll(defaultCourses)
            }
            if (db.gpaCourseDao().count() == 0) {
                db.gpaCourseDao().insertAll(defaultGpaCourses)
            }
            if (db.deadlineDao().count() == 0) {
                db.deadlineDao().insertAll(defaultDeadlines)
            }
            if (db.bookSectionDao().count() == 0) {
                db.bookSectionDao().insertAll(defaultBooks)
            }
        }

        private val defaultCourses = listOf(
            CourseEntity("EL111", "Academic English I", "الإنجليزية الأكاديمية 1", 3, CourseCategory.UNIVERSITY_CORE.name, CourseStatus.COMPLETED.name, 1, 0, null, "Core foundation writing module."),
            CourseEntity("GR101", "Independent Study Skills", "مهارات الدراسة المستقلة", 3, CourseCategory.UNIVERSITY_CORE.name, CourseStatus.COMPLETED.name, 1, 1, null, "Time management and citation basics."),
            CourseEntity("TM103", "Computer Organization", "تنظيم الحاسوب", 4, CourseCategory.FACULTY_REQ.name, CourseStatus.COMPLETED.name, 1, 2, null, "Logic gates, binary arithmetic, CPU cycles."),
            CourseEntity("MT131", "Discrete Mathematics", "الرياضيات المتقطعة", 4, CourseCategory.FACULTY_REQ.name, CourseStatus.COMPLETED.name, 2, 0, null, "Sets, graphs, combinatorics, and proofs."),
            CourseEntity("TM105", "Programming Foundations", "أساسيات البرمجة", 4, CourseCategory.FACULTY_REQ.name, CourseStatus.COMPLETED.name, 2, 1, "TM103", "Object-oriented design and recursion."),
            CourseEntity("EL112", "Academic English II", "الإنجليزية الأكاديمية 2", 3, CourseCategory.UNIVERSITY_CORE.name, CourseStatus.IN_PROGRESS.name, 2, 2, "EL111", "Research paper synthesis."),
            CourseEntity("M251", "Object-Oriented Systems", "الأنظمة كائنية التوجه", 4, CourseCategory.MAJOR_CORE.name, CourseStatus.IN_PROGRESS.name, 3, 0, "TM105", "SOLID principles and design patterns."),
            CourseEntity("M269", "Algorithms & Data Structures", "الخوارزميات وهياكل البيانات", 4, CourseCategory.MAJOR_CORE.name, CourseStatus.IN_PROGRESS.name, 3, 1, "MT131", "Trees, graphs, dynamic programming."),
            CourseEntity("TM254", "Database Management Systems", "أنظمة إدارة قواعد البيانات", 4, CourseCategory.MAJOR_CORE.name, CourseStatus.PLANNED.name, 3, 2, "TM105", "Relational algebra, BCNF, ACID transactions."),
            CourseEntity("TM351", "Data Management & Analysis", "إدارة وتحليل البيانات", 4, CourseCategory.MAJOR_CORE.name, CourseStatus.PLANNED.name, 4, 0, "TM254", "Pipelines, indexing, and query tuning."),
            CourseEntity("TM354", "Software Engineering", "هندسة البرمجيات", 4, CourseCategory.MAJOR_CORE.name, CourseStatus.REMAINING.name, 4, 1, "M251", "Agile architecture, testing, and CI."),
            CourseEntity("TM358", "Machine Learning Electives", "تعلّم الآلة (اختياري)", 3, CourseCategory.ELECTIVE.name, CourseStatus.REMAINING.name, 4, 2, "M269", "Supervised models and evaluation metrics.")
        )

        private val defaultGpaCourses = listOf(
            GpaCourseEntity(courseName = "M251 • Object-Oriented Systems", credits = 4, gradeLabel = SisGrade.A.label),
            GpaCourseEntity(courseName = "M269 • Algorithms & Data Structures", credits = 4, gradeLabel = SisGrade.A_MINUS.label),
            GpaCourseEntity(courseName = "EL112 • Academic English II", credits = 3, gradeLabel = SisGrade.B_PLUS.label)
        )

        private val defaultDeadlines = listOf(
            DeadlineEntity(title = "M269 Graph Traversal Lab", courseCode = "M269", dueText = "Dec 02 • 11:59 PM", typeName = DeadlineType.ASSIGNMENT.name, isCompleted = false),
            DeadlineEntity(title = "M251 Midterm Examination", courseCode = "M251", dueText = "Dec 06 • 10:00 AM", typeName = DeadlineType.EXAM.name, isCompleted = false),
            DeadlineEntity(title = "EL112 Literature Review Quiz", courseCode = "EL112", dueText = "Dec 09 • 02:00 PM", typeName = DeadlineType.QUIZ.name, isCompleted = false),
            DeadlineEntity(title = "Instructor Office Hours (Room B204)", courseCode = "TM254", dueText = "Dec 11 • 01:00 PM", typeName = DeadlineType.OFFICE_HOURS.name, isCompleted = false)
        )

        private val defaultBooks = listOf(
            BookSectionEntity(
                title = "Ch. 4: Trees, Heaps & Graph Traversal (M269)",
                courseCode = "M269",
                content = """
                    Chapter 4 — Trees, Binary Heaps, and Graph Traversal (Course Book M269)
                    Section 4.1 Binary Search Trees (BST):
                    In a Binary Search Tree, every node holds a key such that all keys in its left subtree are strictly less than the node's key, and all keys in its right subtree are strictly greater. Average search, insertion, and deletion take O(log n) time in a balanced BST, degrading to O(n) when skewed.
                    Section 4.2 Binary Min-Heap:
                    A binary min-heap is a complete binary tree stored in an array where the key of every parent node is less than or equal to its children. Finding the minimum element takes O(1) time. Inserting an element (heapify-up) and extracting the minimum (heapify-down) both take O(log n) time.
                    Section 4.3 Breadth-First Search (BFS) vs Depth-First Search (DFS):
                    BFS uses a FIFO queue to explore vertices level by level from a source vertex, guaranteeing the shortest path in unweighted graphs in O(V + E) time. DFS uses a stack (or recursion) to explore as deep as possible before backtracking, useful for cycle detection and topological sorting in O(V + E) time.
                """.trimIndent()
            ),
            BookSectionEntity(
                title = "Ch. 7: Relational Normalization & ACID (TM254)",
                courseCode = "TM254",
                content = """
                    Chapter 7 — Normalization and Transaction Guarantees (Course Book TM254)
                    Section 7.1 Normal Forms:
                    First Normal Form (1NF) requires atomic attribute values with no repeating groups. Second Normal Form (2NF) requires 1NF and eliminates partial dependencies on a composite primary key. Third Normal Form (3NF) requires 2NF and eliminates transitive dependencies between non-key attributes. Boyce-Codd Normal Form (BCNF) requires that for every non-trivial functional dependency X -> Y, X must be a superkey.
                    Section 7.2 ACID Properties:
                    Atomicity ensures a transaction completes entirely or rolls back completely. Consistency ensures every committed transaction preserves database integrity constraints. Isolation ensures concurrent transactions execute without interfering with each other's intermediate states. Durability guarantees committed changes survive system crashes via write-ahead logging (WAL).
                """.trimIndent()
            ),
            BookSectionEntity(
                title = "Ch. 2: SOLID Design Principles (M251)",
                courseCode = "M251",
                content = """
                    Chapter 2 — Object-Oriented Architecture & SOLID (Course Book M251)
                    Single Responsibility Principle (SRP): A class should have only one reason to change, keeping cohesive responsibilities isolated.
                    Open/Closed Principle (OCP): Software entities should be open for extension via interfaces or polymorphism, but closed for modification of tested code.
                    Liskov Substitution Principle (LSP): Subtypes must be substitutable for their base types without breaking expected behavioral invariants.
                    Interface Segregation Principle (ISP): Clients should not be forced to depend on methods they do not use; prefer focused interfaces.
                    Dependency Inversion Principle (DIP): High-level policy modules should depend on abstractions rather than concrete low-level implementations.
                """.trimIndent()
            )
        )
    }
}
