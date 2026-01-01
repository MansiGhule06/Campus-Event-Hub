package com.example.campuseventhub.Activities

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.campuseventhub.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class SplashActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var database: FirebaseDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        val logo: ImageView = findViewById(R.id.logo)
        val appName: TextView = findViewById(R.id.appName)

        // Animate logo
        val logoAnim = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        logo.startAnimation(logoAnim)

        // Animate app name
        val textAnim = AnimationUtils.loadAnimation(this, R.anim.slideup)
        appName.startAnimation(textAnim)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance()

        // After delay, check user session
        Handler(Looper.getMainLooper()).postDelayed({
            checkUserSession()
        }, 2500) // 2.5 seconds
    }

    private fun checkUserSession() {
        val user = auth.currentUser

        if (user != null && user.isEmailVerified) {
            val userId = user.uid
            val userRef = database.reference.child("users").child(userId)

            userRef.addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (snapshot.exists()) {
                        val userType = snapshot.child("userType").value.toString()

                        if (userType == "Student") {
                            startActivity(Intent(this@SplashActivity, StudentHomeActivity::class.java))
                        } else if (userType == "Committee") {
                            startActivity(Intent(this@SplashActivity, ComiteeHomeActivity::class.java))
                        }
                        finish()
                    } else {
                        startActivity(Intent(this@SplashActivity, LoginActivity::class.java))
                        finish()
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    startActivity(Intent(this@SplashActivity, LoginActivity::class.java))
                    finish()
                }
            })
        } else {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}
