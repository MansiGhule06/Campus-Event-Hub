package com.example.campuseventhub.Activities

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.campuseventhub.Models.User
import com.example.campuseventhub.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class RegistrationtActivity : AppCompatActivity() {

    // EditTexts
    private lateinit var etName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var etRollNo: EditText

    // Dropdowns (AutoCompleteTextView)
    private lateinit var spUserType: AutoCompleteTextView
    private lateinit var spDepartment: AutoCompleteTextView
    private lateinit var spYear: AutoCompleteTextView

    private lateinit var btnRegister: Button
    private lateinit var tvLogin: TextView

    // Firebase
    private lateinit var auth: FirebaseAuth
    private lateinit var database: FirebaseDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_registrationt)

        // -------- View Binding --------
        etName = findViewById(R.id.etName)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        etRollNo = findViewById(R.id.etRollNo)

        spUserType = findViewById(R.id.etUserType)
        spDepartment = findViewById(R.id.etDepartment)
        spYear = findViewById(R.id.etYear)

        btnRegister = findViewById(R.id.btnRegister)
        tvLogin = findViewById(R.id.tvLogin)

        // -------- Firebase --------
        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance()

        // -------- Dropdown Data --------
        val userTypes = listOf("Student", "Committee")
        val departments = listOf("Computer", "IT", "Mechanical", "Civil", "ENTC")
        val years = listOf("FE", "SE", "TE", "BE")

        // -------- Adapters --------
        spUserType.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, userTypes)
        )

        spDepartment.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, departments)
        )

        spYear.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, years)
        )

        // -------- Button Click --------
        btnRegister.setOnClickListener {
            registerUser()
        }

        tvLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun registerUser() {

        val name = etName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()
        val rollNo = etRollNo.text.toString().trim()

        val userType = spUserType.text.toString().trim()
        val department = spDepartment.text.toString().trim()
        val year = spYear.text.toString().trim()

        // -------- Validation --------
        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || rollNo.isEmpty()
            || userType.isEmpty() || department.isEmpty() || year.isEmpty()
        ) {
            Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show()
            return
        }

        // -------- Firebase Auth --------
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->

                if (task.isSuccessful) {

                    val firebaseUser = auth.currentUser
                    val userId = firebaseUser?.uid ?: return@addOnCompleteListener

                    val user = User(
                        userId,
                        name,
                        email,
                        password,
                        rollNo,
                        userType,
                        department,
                        year
                    )

                    // Save to Realtime Database
                    database.reference.child("users").child(userId).setValue(user)
                        .addOnSuccessListener {

                            firebaseUser.sendEmailVerification()
                                .addOnCompleteListener {

                                    Toast.makeText(
                                        this,
                                        "Verification email sent. Please verify before login.",
                                        Toast.LENGTH_LONG
                                    ).show()

                                    auth.signOut()

                                    val intent = Intent(this, LoginActivity::class.java)
                                    intent.flags =
                                        Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                    startActivity(intent)
                                    finish()
                                }
                        }

                } else {
                    Toast.makeText(
                        this,
                        "Error: ${task.exception?.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
    }
}
