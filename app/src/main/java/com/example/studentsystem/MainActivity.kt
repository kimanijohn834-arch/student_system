package com.example.studentsystem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.studentsystem.database.StudentDatabaseHelper
import com.example.studentsystem.ui.theme.StudentSystemTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val dbHelper = StudentDatabaseHelper(applicationContext)

        setContent {
            StudentSystemTheme {
                StudentSystemApp(dbHelper)   // ✅ FIXED NAME
            }
        }
    }
}