package com.example.baitap08

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class AuthActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_auth)

        auth = FirebaseAuth.getInstance()

        // If already logged in, go straight to upload/home.
        if (auth.currentUser != null) {
            goMain()
            return
        }

        val emailEt = findViewById<EditText>(R.id.etEmail)
        val passwordEt = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnSignup = findViewById<Button>(R.id.btnSignup)
        val tvStatus = findViewById<TextView>(R.id.tvStatus)

        fun validate(): Pair<String, String>? {
            val email = emailEt.text?.toString()?.trim().orEmpty()
            val password = passwordEt.text?.toString().orEmpty()
            if (email.isBlank() || password.isBlank()) {
                Toast.makeText(this, "Email và mật khẩu không được để trống", Toast.LENGTH_SHORT).show()
                return null
            }
            return email to password
        }

        btnSignup.setOnClickListener {
            val (email, password) = validate() ?: return@setOnClickListener
            tvStatus.text = "Đang tạo tài khoản..."
            auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener {
                    tvStatus.text = "Signup thành công"
                    goMain()
                }
                .addOnFailureListener { e ->
                    tvStatus.text = "Signup thất bại"
                    Toast.makeText(this, e.message ?: "Signup failed", Toast.LENGTH_LONG).show()
                }
        }

        btnLogin.setOnClickListener {
            val (email, password) = validate() ?: return@setOnClickListener
            tvStatus.text = "Đang đăng nhập..."
            auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener {
                    tvStatus.text = "Login thành công"
                    goMain()
                }
                .addOnFailureListener { e ->
                    tvStatus.text = "Login thất bại"
                    Toast.makeText(this, e.message ?: "Login failed", Toast.LENGTH_LONG).show()
                }
        }
    }

    private fun goMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}

