package com.example.quizcraft.activities

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.quizcraft.R
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest

class ProfileActivity : AppCompatActivity() {

    lateinit var bottomSheetDialog: BottomSheetDialog
    var userImageUri: Uri? = null
    var galleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            userImageUri = uri
            if (bottomSheetDialog != null){
                bottomSheetDialog.findViewById<de.hdodenhof.circleimageview.CircleImageView>(R.id.profile_image)?.setImageURI(uri)
            }
        } else {
            Toast.makeText(this, "No image selected", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_profile)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val currentUser = FirebaseAuth.getInstance().currentUser

        val profileImage = findViewById<de.hdodenhof.circleimageview.CircleImageView>(R.id.profile_image)
        val userEmail = findViewById<TextView>(R.id.txtUserEmail)
        val btnEdit = findViewById<MaterialButton>(R.id.btnEdit)
        val edtName = findViewById<EditText>(R.id.edtName)

        userEmail.text = currentUser?.email
        edtName.setText(currentUser?.displayName)


        val btnLogOut = findViewById<MaterialButton>(R.id.btnLogOut)
        btnLogOut.setOnClickListener {
           logout()
        }

        btnEdit.setOnClickListener {
            showBottomSheetDialog()
        }



    }

    private fun logout() {
        val dialog = AlertDialog.Builder(this)
        dialog.setTitle("LOG OUT")
        dialog.setMessage("Are you sure you want to log out?")
        dialog.setIcon(R.drawable.baseline_logout_24)
        dialog.setCancelable(true)
        dialog.setPositiveButton("Yes") { _, _ ->
            FirebaseAuth.getInstance().signOut()
            val intent = Intent(this@ProfileActivity, Login::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
        dialog.setNegativeButton("No") { _, _ -> }
        dialog.show()
    }

    private fun showBottomSheetDialog(){
        bottomSheetDialog = BottomSheetDialog(this)
        bottomSheetDialog.setContentView(R.layout.bottom_sheet_dialog)
        bottomSheetDialog.setCancelable(true)
        bottomSheetDialog.setCanceledOnTouchOutside(false)
        bottomSheetDialog.show()

        val btnUpdateProfile = bottomSheetDialog.findViewById<MaterialButton>(R.id.btnUpdateProfile)
        val btnCancel = bottomSheetDialog.findViewById<MaterialButton>(R.id.btnCancel)
        val edtUpdateName = bottomSheetDialog.findViewById<EditText>(R.id.edtUpdateName)
        val profileImage = bottomSheetDialog.findViewById<de.hdodenhof.circleimageview.CircleImageView>(R.id.profile_image)
        val cardViewEditImage = bottomSheetDialog.findViewById<androidx.cardview.widget.CardView>(R.id.cardViewEditImage)


        btnCancel?.setOnClickListener {
            bottomSheetDialog.dismiss()
        }

        btnUpdateProfile?.setOnClickListener {

            val updateProfile = UserProfileChangeRequest.Builder()
                .setDisplayName(edtUpdateName?.text.toString())
                .build()
            FirebaseAuth.getInstance().currentUser?.updateProfile(updateProfile)?.addOnCompleteListener {
                    task ->
                if (task.isSuccessful) {
                   Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Error updating profile", Toast.LENGTH_SHORT).show()
                }
                bottomSheetDialog.dismiss()
            }

        }

        cardViewEditImage?.setOnClickListener {
            openGallery()
        }

    }

    private fun showImageSourceDialog() {
        val options = arrayOf("Camera", "Gallery")
        AlertDialog.Builder(this)
            .setTitle("Select Image Source")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> Toast.makeText(this, "Camera", Toast.LENGTH_SHORT).show()
                    1 -> openGallery()
                }
            }
            .show()
    }


    private fun openGallery() {
        galleryLauncher.launch("image/*")
    }

}

