package com.example.baitap08

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Force auth flow
        if (auth.currentUser == null) {
            startActivity(Intent(this, AuthActivity::class.java))
            finish()
            return
        }

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val tvUser = findViewById<TextView>(R.id.tvUser)
        val btnOpenWeb = findViewById<Button>(R.id.btnOpenWeb)
        val btnUpload = findViewById<Button>(R.id.btnUpload)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        val user = auth.currentUser
        tvUser.text = "Xin chào: ${user?.email ?: user?.uid}"

        btnOpenWeb.setOnClickListener {
            startActivity(Intent(this, WebViewActivity::class.java).apply {
                // TODO: set your responsive page url here
                putExtra(WebViewActivity.EXTRA_URL, WebViewActivity.DEFAULT_URL)
            })
        }

        btnUpload.setOnClickListener {
            startActivity(Intent(this, UploadVideoActivity::class.java))
        }

        btnLogout.setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, AuthActivity::class.java))
            finish()
        }
    }
}