package com.example.quizcraft.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.quizcraft.R
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth

class Signup : AppCompatActivity() {

    lateinit var firebaseAuth: FirebaseAuth
    lateinit var edtEmail: EditText
    lateinit var edtPassword: EditText
    lateinit var edtConfirmPassword: EditText


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_signup)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        findViewById<TextView>(R.id.txtLogin).setOnClickListener(object : View.OnClickListener {
            override fun onClick(p0: View?) {
                val intent = Intent(this@Signup, Login::class.java)
                startActivity(intent)
                finish()
            }

        })

        firebaseAuth = FirebaseAuth.getInstance()
        edtEmail = findViewById(R.id.edtEmailAddress)
        edtPassword = findViewById(R.id.edtPassword)
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword)

        findViewById<MaterialButton>(R.id.btnSignup)
            .setOnClickListener(object : View.OnClickListener {
                override fun onClick(p0: View?) {
                    signupUser()
                }

            })

    }

    fun signupUser() {

        val userEmail = edtEmail.text.toString()
        val userPassword = edtPassword.text.toString()
        val userConfirmPassword = edtConfirmPassword.text.toString()

        if (userEmail.isBlank() || userPassword.isBlank() || userConfirmPassword.isBlank()) {
            Toast.makeText(this, "Email and Password can't be blank", Toast.LENGTH_SHORT).show()
            return
        }

        if (userPassword != userConfirmPassword) {
            Toast.makeText(this, "Password and Confirm Password do not match", Toast.LENGTH_SHORT)
                .show()
            return
        }

        firebaseAuth.createUserWithEmailAndPassword(userEmail, userPassword)
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    Toast.makeText(this, "User created successfully", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this@Signup, MainActivity::class.java)
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this, "Error creating user.", Toast.LENGTH_SHORT).show()
                }
            }
    }

}