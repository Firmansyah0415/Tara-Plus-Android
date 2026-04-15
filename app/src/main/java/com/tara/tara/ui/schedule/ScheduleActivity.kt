package com.tara.tara.ui.schedule

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.tabs.TabLayout
import com.tara.tara.R
import com.tara.tara.databinding.ActivityScheduleBinding
import com.tara.tara.ui.login.LoginActivity
import com.tara.tara.util.PreferencesManager
import com.tara.tara.util.Resource
import com.tara.tara.viewmodel.schedule.ScheduleViewModel
import kotlinx.coroutines.launch
import kotlin.getValue

class ScheduleActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "ScheduleActivity"
    }

    private lateinit var binding: ActivityScheduleBinding
    private val viewModel: ScheduleViewModel by viewModels()
    private lateinit var upcomingAdapter: UpcomingAdapter
    private lateinit var historyAdapter: UpcomingAdapter
    private lateinit var preferencesManager: PreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityScheduleBinding.inflate(layoutInflater)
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

        Log.d(TAG, "Activity created")

        preferencesManager = PreferencesManager(this)

        // Check if user is logged in
        if (preferencesManager.getToken().isNullOrEmpty()) {
            Log.w(TAG, "No auth token found, redirecting to login")
            redirectToLogin()
            return
        }

        setupToolbar()
        setupTabs()
        setupRecyclerViews()
        setupSwipeRefresh()
        observeViewModel()
    }

    private fun redirectToLogin() {
        Toast.makeText(this, "Silakan login terlebih dahulu", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            title = "Jadwal Pemeriksaan"
        }

        binding.toolbar.setNavigationOnClickListener {
            onBackPressed()
        }
    }

    private fun setupTabs() {
        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                when (tab?.position) {
                    0 -> {
                        // Upcoming tab
                        binding.swipeRefreshUpcoming.visibility = View.VISIBLE
                        binding.swipeRefreshHistory.visibility = View.GONE
                        Log.d(TAG, "Upcoming tab selected")
                    }
                    1 -> {
                        // History tab
                        binding.swipeRefreshUpcoming.visibility = View.GONE
                        binding.swipeRefreshHistory.visibility = View.VISIBLE
                        Log.d(TAG, "History tab selected")
                    }
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun setupRecyclerViews() {
        upcomingAdapter = UpcomingAdapter { schedule ->
            // Handle upcoming schedule click
            Toast.makeText(this, "Jadwal: ${schedule.title}", Toast.LENGTH_SHORT).show()
        }

        historyAdapter = UpcomingAdapter { schedule ->
            // Handle history schedule click
            Toast.makeText(this, "Riwayat: ${schedule.title}", Toast.LENGTH_SHORT).show()
        }

        binding.rvUpcomingSchedules.apply {
            layoutManager = LinearLayoutManager(this@ScheduleActivity)
            adapter = upcomingAdapter
        }

        binding.rvHistorySchedules.apply {
            layoutManager = LinearLayoutManager(this@ScheduleActivity)
            adapter = historyAdapter
        }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefreshUpcoming.setOnRefreshListener {
            Log.d(TAG, "Pull to refresh upcoming schedules")
            viewModel.refreshUpcomingSchedules()
        }

        binding.swipeRefreshHistory.setOnRefreshListener {
            Log.d(TAG, "Pull to refresh schedule history")
            viewModel.refreshScheduleHistory()
        }

        // Set refresh colors
        binding.swipeRefreshUpcoming.setColorSchemeResources(
            android.R.color.holo_blue_bright,
            android.R.color.holo_green_light,
            android.R.color.holo_orange_light,
            android.R.color.holo_red_light
        )

        binding.swipeRefreshHistory.setColorSchemeResources(
            android.R.color.holo_blue_bright,
            android.R.color.holo_green_light,
            android.R.color.holo_orange_light,
            android.R.color.holo_red_light
        )
    }

    private fun observeViewModel() {
        // Observe upcoming schedules
        lifecycleScope.launch {
            viewModel.upcomingSchedules.collect { resource ->
                Log.d(TAG, "Upcoming schedules state: $resource")

                binding.swipeRefreshUpcoming.isRefreshing = false

                when (resource) {
                    is Resource.Loading -> {
                        Log.d(TAG, "Loading upcoming schedules")
                        if (!binding.swipeRefreshUpcoming.isRefreshing) {
                            binding.progressBarUpcoming.visibility = View.VISIBLE
                        }
                        binding.rvUpcomingSchedules.visibility = View.GONE
                        binding.layoutEmptyUpcoming.visibility = View.GONE
                    }
                    is Resource.Success -> {
                        Log.d(TAG, "Success upcoming schedules")
                        binding.progressBarUpcoming.visibility = View.GONE

                        val schedules = resource.data ?: emptyList()
                        Log.d(TAG, "Upcoming schedules count: ${schedules.size}")

                        if (schedules.isEmpty()) {
                            binding.rvUpcomingSchedules.visibility = View.GONE
                            binding.layoutEmptyUpcoming.visibility = View.VISIBLE
                        } else {
                            binding.rvUpcomingSchedules.visibility = View.VISIBLE
                            binding.layoutEmptyUpcoming.visibility = View.GONE
                            upcomingAdapter.submitList(schedules)
                        }
                    }
                    is Resource.Error -> {
                        Log.e(TAG, "Error upcoming schedules: ${resource.message}")
                        binding.progressBarUpcoming.visibility = View.GONE
                        binding.rvUpcomingSchedules.visibility = View.GONE
                        binding.layoutEmptyUpcoming.visibility = View.VISIBLE

                        if (resource.message?.contains("Sesi telah berakhir") == true) {
                            redirectToLogin()
                        } else {
                            Toast.makeText(this@ScheduleActivity, "Error: ${resource.message}", Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }
        }

        // Observe schedule history
        lifecycleScope.launch {
            viewModel.scheduleHistory.collect { resource ->
                Log.d(TAG, "Schedule history state: $resource")

                binding.swipeRefreshHistory.isRefreshing = false

                when (resource) {
                    is Resource.Loading -> {
                        Log.d(TAG, "Loading schedule history")
                        if (!binding.swipeRefreshHistory.isRefreshing) {
                            binding.progressBarHistory.visibility = View.VISIBLE
                        }
                        binding.rvHistorySchedules.visibility = View.GONE
                        binding.layoutEmptyHistory.visibility = View.GONE
                    }
                    is Resource.Success -> {
                        Log.d(TAG, "Success schedule history")
                        binding.progressBarHistory.visibility = View.GONE

                        val schedules = resource.data ?: emptyList()
                        Log.d(TAG, "Schedule history count: ${schedules.size}")

                        if (schedules.isEmpty()) {
                            binding.rvHistorySchedules.visibility = View.GONE
                            binding.layoutEmptyHistory.visibility = View.VISIBLE
                        } else {
                            binding.rvHistorySchedules.visibility = View.VISIBLE
                            binding.layoutEmptyHistory.visibility = View.GONE
                            historyAdapter.submitList(schedules)
                        }
                    }
                    is Resource.Error -> {
                        Log.e(TAG, "Error schedule history: ${resource.message}")
                        binding.progressBarHistory.visibility = View.GONE
                        binding.rvHistorySchedules.visibility = View.GONE
                        binding.layoutEmptyHistory.visibility = View.VISIBLE

                        if (resource.message?.contains("Sesi telah berakhir") == true) {
                            redirectToLogin()
                        } else {
                            Toast.makeText(this@ScheduleActivity, "Error: ${resource.message}", Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }
        }
    }
}