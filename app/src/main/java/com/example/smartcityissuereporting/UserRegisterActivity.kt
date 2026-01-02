package com.example.smartcityissuereporting

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.smartcityissuereporting.databinding.ActivityUserRegisterBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase


class UserRegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUserRegisterBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        binding.registerBtn.setOnClickListener {
            registerUser()
        }

        binding.loginRedirect.setOnClickListener {
            startActivity(Intent(this, UserLoginActivity::class.java))
            finish()
        }
    }

    private fun registerUser() {

        val name = binding.nameEdt.text.toString().trim()
        val email = binding.emailEdt.text.toString().trim()
        val password = binding.passwordEdt.text.toString().trim()
        val confirmPassword = binding.confirmPasswordEdt.text.toString().trim()

        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show()
            return
        }

        if (password.length < 6) {
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
            return
        }

        if (password != confirmPassword) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
            return
        }

        binding.registerProgress.visibility = View.VISIBLE

        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener {

                val uid = auth.currentUser!!.uid

                // ✅ SAVE USER DATA + ROLE TO FIRESTORE
                val userMap = hashMapOf(
                    "name" to name,
                    "email" to email,
                    "role" to "USER",
                    "uid" to uid
                )

                db.collection("users")
                    .document(uid)
                    .set(userMap)
                    .addOnSuccessListener {

                        binding.registerProgress.visibility = View.GONE

                        Toast.makeText(
                            this,
                            "Registration Successful ✅",
                            Toast.LENGTH_SHORT
                        ).show()
                        FirebaseMessaging.getInstance().token
                            .addOnSuccessListener { token ->
                                val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@addOnSuccessListener
                                Firebase.firestore.collection("users")
                                    .document(uid)
                                    .set(mapOf("fcmToken" to token), com.google.firebase.firestore.SetOptions.merge())
                            }


                        startActivity(Intent(this, UserDashboardActivity::class.java))
                        finish()
                    }
            }
            .addOnFailureListener {
                binding.registerProgress.visibility = View.GONE
                Toast.makeText(this, it.message, Toast.LENGTH_LONG).show()
            }
    }
}
