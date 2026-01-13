package com.example.studentsystem.database

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.text.SimpleDateFormat
import java.util.*

// Student Data Class
data class Student(
    val id: Int = 0,
    val studentId: String,
    val firstName: String,
    val lastName: String,
    val email: String,
    val course: String,
    val year: Int,
    val gpa: Double,
    val enrollmentDate: String = SimpleDateFormat("yyyy-MM-dd").format(Date()),
    val status: String = "Active"
)

// Database Helper
class StudentDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "student_system.db", null, 1) {

    companion object {
        private const val TABLE = "students"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                student_id TEXT UNIQUE NOT NULL,
                first_name TEXT NOT NULL,
                last_name TEXT NOT NULL,
                email TEXT NOT NULL,
                course TEXT NOT NULL,
                year INTEGER NOT NULL,
                gpa REAL NOT NULL,
                enrollment_date TEXT NOT NULL,
                status TEXT DEFAULT 'Active'
            )
        """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE")
        onCreate(db)
    }

    fun addStudent(s: Student): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("student_id", s.studentId)
            put("first_name", s.firstName)
            put("last_name", s.lastName)
            put("email", s.email)
            put("course", s.course)
            put("year", s.year)
            put("gpa", s.gpa)
            put("enrollment_date", s.enrollmentDate)
            put("status", s.status)
        }
        val res = db.insert(TABLE, null, values)
        db.close()
        return res
    }

    fun getAllStudents(): List<Student> {
        val list = mutableListOf<Student>()
        val db = readableDatabase
        val c = db.rawQuery("SELECT * FROM $TABLE ORDER BY id DESC", null)

        if (c.moveToFirst()) {
            do {
                list.add(
                    Student(
                        id = c.getInt(0),
                        studentId = c.getString(1),
                        firstName = c.getString(2),
                        lastName = c.getString(3),
                        email = c.getString(4),
                        course = c.getString(5),
                        year = c.getInt(6),
                        gpa = c.getDouble(7),
                        enrollmentDate = c.getString(8),
                        status = c.getString(9)
                    )
                )
            } while (c.moveToNext())
        }

        c.close()
        db.close()
        return list
    }

    fun updateStudent(s: Student): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("student_id", s.studentId)
            put("first_name", s.firstName)
            put("last_name", s.lastName)
            put("email", s.email)
            put("course", s.course)
            put("year", s.year)
            put("gpa", s.gpa)
            put("enrollment_date", s.enrollmentDate)
            put("status", s.status)
        }
        val res = db.update(TABLE, values, "id=?", arrayOf(s.id.toString()))
        db.close()
        return res
    }

    fun deleteStudent(id: Int): Int {
        val db = writableDatabase
        val res = db.delete(TABLE, "id=?", arrayOf(id.toString()))
        db.close()
        return res
    }

    fun searchStudents(q: String): List<Student> {
        val list = mutableListOf<Student>()
        val db = readableDatabase
        val c = db.rawQuery(
            """
            SELECT * FROM $TABLE
            WHERE first_name LIKE ? OR last_name LIKE ?
            OR student_id LIKE ? OR course LIKE ?
        """.trimIndent(),
            arrayOf("%$q%", "%$q%", "%$q%", "%$q%")
        )

        if (c.moveToFirst()) {
            do {
                list.add(
                    Student(
                        id = c.getInt(0),
                        studentId = c.getString(1),
                        firstName = c.getString(2),
                        lastName = c.getString(3),
                        email = c.getString(4),
                        course = c.getString(5),
                        year = c.getInt(6),
                        gpa = c.getDouble(7),
                        enrollmentDate = c.getString(8),
                        status = c.getString(9)
                    )
                )
            } while (c.moveToNext())
        }

        c.close()
        db.close()
        return list
    }

    fun getTotalStudents(): Int {
        val db = readableDatabase
        val c = db.rawQuery("SELECT COUNT(*) FROM $TABLE", null)
        c.moveToFirst()
        val count = c.getInt(0)
        c.close()
        db.close()
        return count
    }

    fun getAverageGPA(): Double {
        val db = readableDatabase
        val c = db.rawQuery("SELECT AVG(gpa) FROM $TABLE", null)
        c.moveToFirst()
        val avg = c.getDouble(0)
        c.close()
        db.close()
        return avg
    }
}