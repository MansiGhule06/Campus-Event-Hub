package com.example.campuseventhub.Models

data class User(

    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val rollNo: String = "",
    val userType: String = "",   // Student / Committee
    val department: String = "",
    val year: String = ""

)
