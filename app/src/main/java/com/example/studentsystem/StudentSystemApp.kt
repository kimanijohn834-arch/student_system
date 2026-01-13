package com.example.studentsystem

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.studentsystem.database.Student
import com.example.studentsystem.database.StudentDatabaseHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentSystemApp(db: StudentDatabaseHelper) {

    var students by remember { mutableStateOf(db.getAllStudents()) }
    var searchQuery by remember { mutableStateOf("") }

    var showAddDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    var selectedStudent by remember { mutableStateOf<Student?>(null) }

    var studentId by remember { mutableStateOf("") }
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var course by remember { mutableStateOf("") }
    var year by remember { mutableStateOf(1) }
    var gpa by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Active") }

    fun refreshStudents() {
        students = db.getAllStudents()
    }

    fun clearForm() {
        studentId = ""
        firstName = ""
        lastName = ""
        email = ""
        course = ""
        year = 1
        gpa = ""
        status = "Active"
        selectedStudent = null
    }

    fun fillFormForEdit(student: Student) {
        selectedStudent = student
        studentId = student.studentId
        firstName = student.firstName
        lastName = student.lastName
        email = student.email
        course = student.course
        year = student.year
        gpa = student.gpa.toString()
        status = student.status
    }

    fun saveStudent() {
        if (
            studentId.isBlank() || firstName.isBlank() || lastName.isBlank() ||
            email.isBlank() || course.isBlank() || gpa.isBlank()
        ) return

        val gpaValue = gpa.toDoubleOrNull() ?: return

        val student = Student(
            id = selectedStudent?.id ?: 0,
            studentId = studentId,
            firstName = firstName,
            lastName = lastName,
            email = email,
            course = course,
            year = year,
            gpa = gpaValue,
            status = status
        )

        if (selectedStudent == null) {
            db.addStudent(student)
        } else {
            db.updateStudent(student)
        }

        refreshStudents()
        clearForm()
        showAddDialog = false
        showEditDialog = false
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Student System") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                clearForm()
                showAddDialog = true
            }) {
                Icon(Icons.Default.Add, "Add")
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {

            OutlinedTextField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                    students = if (it.isBlank()) db.getAllStudents()
                    else db.searchStudents(it)
                },
                label = { Text("Search students") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Search, null) }
            )

            Spacer(Modifier.height(16.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(students) { student ->
                    StudentCard(
                        student = student,
                        onEditClick = {
                            fillFormForEdit(student)
                            showEditDialog = true
                        },
                        onDeleteClick = {
                            selectedStudent = student
                            showDeleteDialog = true
                        }
                    )
                }
            }
        }

        if (showAddDialog) {
            StudentFormDialog(
                title = "Add Student",
                studentId = studentId,
                firstName = firstName,
                lastName = lastName,
                email = email,
                course = course,
                year = year,
                gpa = gpa,
                status = status,
                onStudentIdChange = { studentId = it },
                onFirstNameChange = { firstName = it },
                onLastNameChange = { lastName = it },
                onEmailChange = { email = it },
                onCourseChange = { course = it },
                onYearChange = { year = it },
                onGpaChange = { gpa = it },
                onStatusChange = { status = it },
                onSave = { saveStudent() },
                onDismiss = { clearForm(); showAddDialog = false }
            )
        }

        if (showEditDialog) {
            StudentFormDialog(
                title = "Edit Student",
                studentId, firstName, lastName, email,
                course, year, gpa, status,
                { studentId = it }, { firstName = it }, { lastName = it },
                { email = it }, { course = it }, { year = it },
                { gpa = it }, { status = it },
                onSave = { saveStudent() },
                onDismiss = { clearForm(); showEditDialog = false },
                showDeleteButton = true,
                onDelete = {
                    selectedStudent?.let {
                        db.deleteStudent(it.id)
                        refreshStudents()
                        clearForm()
                        showEditDialog = false
                    }
                }
            )
        }

        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Delete Student") },
                text = { Text("Delete ${selectedStudent?.firstName}?") },
                confirmButton = {
                    TextButton(onClick = {
                        selectedStudent?.let {
                            db.deleteStudent(it.id)
                            refreshStudents()
                        }
                        showDeleteDialog = false
                    }) { Text("Delete") }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}
@Composable
fun StudentCard(
    student: Student,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1.0f)) {
                Text(
                    text = "${student.firstName} ${student.lastName}",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(text = "ID: ${student.studentId}", style = MaterialTheme.typography.bodySmall)
                Text(text = student.course, style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onEditClick) {
                Icon(Icons.Default.Edit, contentDescription = "Edit")
            }
            IconButton(onClick = onDeleteClick) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentFormDialog(
    title: String,
    studentId: String,
    firstName: String,
    lastName: String,
    email: String,
    course: String,
    year: Int,
    gpa: String,
    status: String,
    onStudentIdChange: (String) -> Unit,
    onFirstNameChange: (String) -> Unit,
    onLastNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onCourseChange: (String) -> Unit,
    onYearChange: (Int) -> Unit,
    onGpaChange: (String) -> Unit,
    onStatusChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
    showDeleteButton: Boolean = false,
    onDelete: () -> Unit = {}
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    OutlinedTextField(value = studentId, onValueChange = onStudentIdChange, label = { Text("Student ID") })
                    OutlinedTextField(value = firstName, onValueChange = onFirstNameChange, label = { Text("First Name") })
                    OutlinedTextField(value = lastName, onValueChange = onLastNameChange, label = { Text("Last Name") })
                    OutlinedTextField(value = email, onValueChange = onEmailChange, label = { Text("Email") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
                    OutlinedTextField(value = course, onValueChange = onCourseChange, label = { Text("Course") })

                    Text("Year: $year", modifier = Modifier.padding(top = 8.dp))
                    Slider(value = year.toFloat(), onValueChange = { onYearChange(it.toInt()) }, valueRange = 1f..4f, steps = 2)

                    OutlinedTextField(value = gpa, onValueChange = onGpaChange, label = { Text("GPA") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                }
            }
        },
        confirmButton = {
            Button(onClick = onSave) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
