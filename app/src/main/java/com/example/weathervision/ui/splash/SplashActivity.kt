package com.example.weathervision.ui.splash

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.view.animation.OvershootInterpolator
import androidx.appcompat.app.AppCompatActivity
import com.example.weathervision.databinding.ActivitySplashBinding
import com.example.weathervision.ui.home.HomeActivity

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        startAnimations()
    }

    private fun startAnimations() {

        binding.logo.apply {
            scaleX = 0f
            scaleY = 0f
            alpha = 0f
            rotation = -25f
        }

        val scaleX = ObjectAnimator.ofFloat(binding.logo, "scaleX", 0f, 1f)
        val scaleY = ObjectAnimator.ofFloat(binding.logo, "scaleY", 0f, 1f)
        val fadeIn = ObjectAnimator.ofFloat(binding.logo, "alpha", 0f, 1f)
        val rotate = ObjectAnimator.ofFloat(binding.logo, "rotation", -25f, 0f)

        AnimatorSet().apply {
            playTogether(scaleX, scaleY, fadeIn, rotate)
            duration = 1800
            interpolator = OvershootInterpolator()
            start()
        }

        binding.root.postDelayed({
            startActivity(Intent(this, HomeActivity::class.java))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish()
        }, 3500)
    }
}