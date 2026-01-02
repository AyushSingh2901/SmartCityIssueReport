package com.example.smartcityissuereporting

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.smartcityissuereporting.databinding.ActivityUserLoginBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase



class UserLoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUserLoginBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        // ✅ LOGIN BUTTON
        binding.loginBtn.setOnClickListener {
            loginUser()
        }

        // ✅ GO TO REGISTER PAGE
        binding.registerText.setOnClickListener {
            startActivity(Intent(this, UserRegisterActivity::class.java))
        }
    }

    private fun loginUser() {

        val email = binding.emailEt.text.toString().trim()
        val password = binding.passwordEt.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "All fields required", Toast.LENGTH_SHORT).show()
            return
        }

        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener {

                val uid = auth.currentUser!!.uid

                // ✅ CHECK USER ROLE FROM FIRESTORE
                db.collection("users")
                    .document(uid)
                    .get()
                    .addOnSuccessListener { doc ->

                        if (doc.exists()) {
                            val role = doc.getString("role")

                            if (role == "USER") {

                                Toast.makeText(
                                    this,
                                    "User Login Successful ✅",
                                    Toast.LENGTH_SHORT
                                ).show()
                                FirebaseMessaging.getInstance().token
                                    .addOnSuccessListener { token ->
                                        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@addOnSuccessListener
                                        Firebase.firestore.collection("users")
                                            .document(uid)
                                            .set(mapOf("fcmToken" to token), com.google.firebase.firestore.SetOptions.merge())
                                    }


                                startActivity(
                                    Intent(this, UserDashboardActivity::class.java)
                                )
                                finish()

                            } else {
                                Toast.makeText(
                                    this,
                                    "Admin login not allowed here ❌",
                                    Toast.LENGTH_LONG
                                ).show()
                                auth.signOut()
                            }

                        } else {
                            Toast.makeText(
                                this,
                                "User record not found ❌",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
            }
            .addOnFailureListener {
                Toast.makeText(this, it.message, Toast.LENGTH_LONG).show()
            }
    }
}
