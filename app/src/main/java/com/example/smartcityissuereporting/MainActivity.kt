package com.example.smartcityissuereporting

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private val splashDelay: Long = 3000 // 3 seconds

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Hide action bar
        supportActionBar?.hide()

        // Initialize views
        val logo: ImageView = findViewById(R.id.logo)
        val appName: TextView = findViewById(R.id.appName)
        val tagline: TextView = findViewById(R.id.tagline)
        val buildings: ImageView = findViewById(R.id.buildings)

        // Load animations
        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        val slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up)
        val zoomIn = AnimationUtils.loadAnimation(this, R.anim.zoom_in)
        val slideInRight = AnimationUtils.loadAnimation(this, R.anim.slide_in_right)

        // Apply animations
        logo.startAnimation(zoomIn)

        Handler(Looper.getMainLooper()).postDelayed({
            appName.startAnimation(fadeIn)
        }, 500)

        Handler(Looper.getMainLooper()).postDelayed({
            tagline.startAnimation(slideUp)
        }, 1000)

        Handler(Looper.getMainLooper()).postDelayed({
            buildings.startAnimation(slideInRight)
        }, 1500)

        // Navigate to main activity after delay
        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this@MainActivity, RoleSelectionActivity::class.java))
            finish()
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }, splashDelay)
    }
}