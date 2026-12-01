package com.example.findu.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.findu.MainActivity
import com.example.findu.databinding.ActivityRegisterBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance().reference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnRegister.setOnClickListener {
            val fullName = binding.etRegFullName.text.toString().trim()
            val studentId = binding.etRegStudentId.text.toString().trim()
            val email = binding.etRegEmail.text.toString().trim()
            val password = binding.etRegPassword.text.toString().trim()

            if (fullName.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!studentId.matches(Regex("^\\d{8}$"))) {
                binding.etRegStudentId.error = "Student ID must be exactly 8 numbers"
                binding.etRegStudentId.requestFocus()
                return@setOnClickListener
            }

            if (password.length < 6) {
                binding.etRegPassword.error = "Password must be at least 6 characters"
                binding.etRegPassword.requestFocus()
                return@setOnClickListener
            }

            binding.btnRegister.isEnabled = false
            auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener { result ->
                    val uid = result.user?.uid ?: return@addOnSuccessListener
                    val userProfile = mapOf(
                        "uid" to uid,
                        "fullName" to fullName,
                        "studentId" to studentId,
                        "email" to email
                    )
                    database.child("users").child(uid).setValue(userProfile)
                        .addOnSuccessListener {
                            Toast.makeText(this, "Account created!", Toast.LENGTH_SHORT).show()
                            val intent = Intent(this, MainActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            }
                            startActivity(intent)
                            finish()
                        }
                        .addOnFailureListener { e ->
                            binding.btnRegister.isEnabled = true
                            Toast.makeText(this, "Profile error: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                }
                .addOnFailureListener { e ->
                    binding.btnRegister.isEnabled = true
                    Toast.makeText(this, "Registration failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }

        binding.tvGoToLogin.setOnClickListener {
            finish()
        }
    }
}