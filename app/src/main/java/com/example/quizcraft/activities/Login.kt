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
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth

class Login : AppCompatActivity() {

    lateinit var firebaseAuth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        firebaseAuth = FirebaseAuth.getInstance()

        if (firebaseAuth.currentUser != null){
            redirect()
        }

         findViewById<TextView>(R.id.txtSignup).setOnClickListener(object : View.OnClickListener{
             override fun onClick(p0: View?) {
                val intent = Intent(this@Login, Signup::class.java)
                 startActivity(intent)
                 finish()
             }

         })

        findViewById<MaterialButton>(R.id.btnLogin).setOnClickListener {
            loginUser()
        }

        findViewById<TextView>(R.id.txtForgotPassword).setOnClickListener {
            forgotPasswordBottomDialog()
        }



    }



    fun loginUser(){
        val userEmail = findViewById<EditText>(R.id.edtEmail).text.toString()
        val userPassword = findViewById<EditText>(R.id.edtPasswordLogin).text.toString()

        if(userEmail.isBlank() || userPassword.isBlank()){
            Toast.makeText(this, "Email and Password can't be blank", Toast.LENGTH_SHORT).show()
            return
        }

        firebaseAuth.signInWithEmailAndPassword(userEmail, userPassword)
            .addOnCompleteListener {
                if (it.isSuccessful){
                    val intent = Intent(this, MainActivity::class.java)
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this, "Error logging in user.", Toast.LENGTH_SHORT).show()
                }
            }.addOnFailureListener {
                Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show()
            }



    }

    private fun redirect(){
        val intent = Intent(this@Login, MainActivity::class.java)
        startActivity(intent)
        finish()
    }

    private fun forgotPasswordBottomDialog(){
        val bottomSheetDialog = BottomSheetDialog(this)
        bottomSheetDialog.setContentView(R.layout.forgot_password_dialog)
        bottomSheetDialog.show()
        bottomSheetDialog.setCancelable(true)
        bottomSheetDialog.setCanceledOnTouchOutside(true)

        bottomSheetDialog.findViewById<MaterialButton>(R.id.btnResetPassword)?.setOnClickListener {
            val email = bottomSheetDialog.findViewById<EditText>(R.id.edtEmailReset)?.text.toString()
            if (email.isEmpty()){
                Toast.makeText(this, "Email cannot be empty", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            firebaseAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener {
                    if (it.isSuccessful){
                        Toast.makeText(this, "Password reset email sent to $email", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, "Error: ${it.exception?.message}", Toast.LENGTH_SHORT).show()
                    }
                    bottomSheetDialog.dismiss()
                }
        }

    }
}