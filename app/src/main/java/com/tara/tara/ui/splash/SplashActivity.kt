package com.tara.tara.ui.splash

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import com.tara.tara.MainActivity
import com.tara.tara.R
import com.tara.tara.databinding.ActivitySplashBinding
import com.tara.tara.ui.login.LoginActivity
import com.tara.tara.util.PreferencesManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding
    @Inject
    lateinit var preferencesManager: PreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)

        // 1. Atur layout untuk activity ini terlebih dahulu.
        // Ini adalah langkah "membangun ruangan".
        setContentView(binding.root)

        // 2. Setelah layout ada, baru kita bisa memanipulasi window-nya (mengecat dinding).
        // fullscreen
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false)
            window.insetsController?.let {
                it.hide(WindowInsets.Type.statusBars())
                it.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                    View.SYSTEM_UI_FLAG_FULLSCREEN or
                            View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    )
        }

        // Load Animation
        val logoAnim = AnimationUtils.loadAnimation(this, R.anim.wipe_in_up)

        //Start Animation
        binding.ivLogoMain.startAnimation(logoAnim)

        Handler(Looper.getMainLooper()).postDelayed({
            checkAuthStatus()
        }, 1500) // Waktu tunda 1.5 detik
    }

    private fun checkAuthStatus() {
        val intent = if (preferencesManager.isLoggedIn()) {
            Intent(this, MainActivity::class.java)
        } else {
            // Jika belum login, arahkan ke LoginActivity
            Intent(this, LoginActivity::class.java)
        }

        // Menambahkan flag untuk membersihkan stack activity
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish() // Menutup SplashActivity agar tidak bisa kembali
    }
}