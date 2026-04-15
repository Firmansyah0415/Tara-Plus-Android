package com.tara.tara

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.badge.BadgeDrawable
import com.tara.tara.databinding.ActivityMainBinding
import com.tara.tara.ui.consultation.ConsultationFragment
import com.tara.tara.ui.home.HomeFragment
import com.tara.tara.ui.notification.NotificationFragment
import com.tara.tara.ui.profile.ProfileFragment
import com.tara.tara.viewmodel.notification.NotificationViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlin.getValue

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val notificationViewModel: NotificationViewModel by viewModels()
    private var notificationBadge: BadgeDrawable? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // bikin status bar transparan sekali untuk semua activity
        WindowCompat.setDecorFitsSystemWindows(window, false)

        // atur warna status bar
        window.statusBarColor = getColor(R.color.primary)

        // atur warna teks/icon status bar → true = icon gelap (hitam), false = icon terang (putih)
        WindowInsetsControllerCompat(window, window.decorView)
            .isAppearanceLightStatusBars = true

        // otomatis kasih padding top di root view sesuai status bar
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { view, insets ->
            val statusBarInsets = insets.getInsets(WindowInsetsCompat.Type.statusBars())
            view.setPadding(
                view.paddingLeft,
                statusBarInsets.top,
                view.paddingRight,
                view.paddingBottom
            )
            insets
        }

        setupBottomNavigation()
        //setupNotificationBadge()
        observeNotificationCount()

        // Memuat HomeFragment hanya jika Activity baru dibuat
        if (savedInstanceState == null) {
            binding.bottomNavigation.selectedItemId = R.id.nav_home
        }

        // Load notifications to get unread count
        notificationViewModel.loadNotifications()
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    replaceFragment(HomeFragment())
                    true
                }
                R.id.nav_consultation -> {
                    replaceFragment(ConsultationFragment())
                    true
                }
//                R.id.nav_notification -> {
//                    replaceFragment(NotificationFragment())
//                    true
//                }
                R.id.nav_profile -> {
                    replaceFragment(ProfileFragment())
                    true
                }
                else -> false
            }
        }
    }

//    private fun setupNotificationBadge() {
//        notificationBadge = binding.bottomNavigation.getOrCreateBadge(R.id.nav_notification)
//        notificationBadge?.apply {
//            backgroundColor = getColor(R.color.error)
//            badgeTextColor = getColor(R.color.white)
//            isVisible = false
//        }
//    }

    private fun observeNotificationCount() {
        lifecycleScope.launch {
            notificationViewModel.uiState.collect { state ->
                val unreadCount = state.notifications.count { !it.isRead }
                updateNotificationBadge(unreadCount)
            }
        }
    }

    private fun updateNotificationBadge(count: Int) {
        notificationBadge?.apply {
            if (count > 0) {
                number = count
                isVisible = true
            } else {
                isVisible = false
            }
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        // Menggunakan FragmentManager untuk transaksi Fragment
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}