package com.tara.tara.ui.home

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.tara.tara.R
import com.tara.tara.data.model.EducationCategory
import com.tara.tara.data.model.Schedule
import com.tara.tara.data.model.User
import com.tara.tara.databinding.FragmentHomeBinding
import com.tara.tara.ui.balita.BalitaActivity
import com.tara.tara.ui.bmi.BmiInputActivity
import com.tara.tara.ui.education.EducationActivity
import com.tara.tara.ui.education.EducationDetailActivity
import com.tara.tara.ui.education.adapter.EducationHomeAdapter
import com.tara.tara.ui.recipe.RecipeActivity
import com.tara.tara.ui.schedule.ScheduleActivity
import com.tara.tara.util.PreferencesManager
import com.tara.tara.util.Resource
import com.tara.tara.viewmodel.education.EducationViewModel
import com.tara.tara.viewmodel.home.HomeViewModel
import com.tara.tara.viewmodel.schedule.ScheduleViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.getValue
import com.bumptech.glide.signature.ObjectKey
import com.bumptech.glide.load.engine.DiskCacheStrategy

@AndroidEntryPoint
class HomeFragment : Fragment() {

    companion object {
        private const val TAG = "HomeFragment"
    }

    @Inject
    lateinit var preferencesManager: PreferencesManager

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels()
    private val scheduleViewModel: ScheduleViewModel by viewModels()
    private val educationViewModel: EducationViewModel by viewModels()
    private lateinit var menuAdapter: HomeMenuAdapter
    private lateinit var scheduleAdapter: UpcomingScheduleAdapter
    private lateinit var educationAdapter: EducationHomeAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupScheduleRecyclerView()
        setupEducationRecyclerView()
        setupClickListeners()
        setupSwipeRefresh()

        // Tampilkan data awal dari cache untuk respon UI yang cepat
        setupInitialDataFromCache()

        // Amati perubahan data dari ViewModel
        observeViewModel()
        observeScheduleViewModel()
        observeEducationData()

        // Minta ViewModel memuat data terbaru dari server
        viewModel.loadInitialData()
    }

    // --- SETUP ADAPTER EDUKASI ---
    private fun setupEducationRecyclerView() {
        educationAdapter = EducationHomeAdapter { education ->
            // Handle klik item, arahkan ke Detail Activity
            val intent = Intent(context, EducationDetailActivity::class.java)
            // Kirim slug atau object education (sesuai kebutuhan DetailActivity)
            intent.putExtra("EXTRA_EDUCATION_SLUG", education.slug)
            // Jika DetailActivity butuh object lengkap (harus Parcelable), gunakan:
            // intent.putExtra("EXTRA_EDUCATION_DATA", education)
            startActivity(intent)
        }

        binding.rvEducation.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = educationAdapter
        }
    }

    // --- OBSERVE DATA DARI EDUCATION VIEWMODEL ---
    private fun observeEducationData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Perhatikan: Kita memanggil educationViewModel, bukan viewModel (HomeViewModel)
                educationViewModel.categoriesWithEducations.collect { resource ->
                    when (resource) {
                        is Resource.Success -> {
                            resource.data?.let { categories ->
                                processAndShowEducation(categories)
                            }
                        }
                        is Resource.Error -> {
                            Log.e(TAG, "Error loading education: ${resource.message}")
                            binding.layoutEducationSection.visibility = View.GONE
                        }
                        is Resource.Loading -> {
                            // Opsional: Bisa tampilkan shimmer khusus section edukasi
                        }
                    }
                }
            }
        }
    }

    /**
     * LOGIKA FILTER & SORTING (Flatten -> Sort -> Take 5)
     */
    private fun processAndShowEducation(categories: List<EducationCategory>) {
        // 1. Gabungkan semua educationPosts dari setiap kategori menjadi satu list
        val allPosts = categories.flatMap { category ->
            category.educationPosts.map { education ->
                // Suntikkan nama kategori ke dalam object education agar muncul di card UI
                education.apply {
                    parentCategoryName = category.name
                }
            }
        }

        // 2. Urutkan berdasarkan tanggal (created_at) terbaru (Descending)
        // Pastikan format string tanggal di API adalah ISO 8601 agar sorting string valid
        val sortedPosts = allPosts.sortedByDescending { it.createdAt }

        // 3. Ambil 5 data teratas
        val top5Posts = sortedPosts.take(5)

        // 4. Update UI
        if (top5Posts.isNotEmpty()) {
            binding.layoutEducationSection.visibility = View.VISIBLE
            educationAdapter.submitList(top5Posts)
        } else {
            binding.layoutEducationSection.visibility = View.GONE
        }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefreshLayout.setOnRefreshListener {
            // Saat di-swipe, muat ulang data dari kedua ViewModel
            Log.d(TAG, "Swipe to refresh triggered.")
            viewModel.loadInitialData()
            scheduleViewModel.refreshUpcomingSchedules()
            //educationViewModel.refreshData()
        }
    }

    private fun setupRecyclerView() {
        menuAdapter = HomeMenuAdapter { menuItem ->
            when (menuItem.id) {
                1 -> startActivity(Intent(context, BmiInputActivity::class.java))
                2 -> startActivity(Intent(context, BalitaActivity::class.java))
                3 -> startActivity(Intent(context, EducationActivity::class.java))
                4 -> startActivity(Intent(context, RecipeActivity::class.java))
                5 -> startActivity(Intent(context, ScheduleActivity::class.java))

            }
        }
        binding.rvMenu.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = menuAdapter
        }
    }

    private fun setupScheduleRecyclerView() {
        // DIUBAH: Gunakan adapter baru, UpcomingScheduleAdapter
        scheduleAdapter = UpcomingScheduleAdapter {
            // Arahkan ke halaman daftar jadwal, bukan detail
            startActivity(Intent(context, ScheduleActivity::class.java))
        }
        binding.rvUpcomingSchedule.apply {
            // DIUBAH: Gunakan LinearLayoutManager horizontal agar lebih menarik di Home
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = scheduleAdapter
        }
    }

    private fun setupClickListeners() {
        binding.tvSeeAllSchedule.setOnClickListener {
            startActivity(Intent(context, ScheduleActivity::class.java))
        }

        binding.tvSeeAllEducation.setOnClickListener {
            startActivity(Intent(context, EducationActivity::class.java))
        }
    }

    private fun observeViewModel() {
        viewModel.menuItems.observe(viewLifecycleOwner) { menuItems ->
            menuAdapter.submitList(menuItems)
        }

        // Observer untuk data user
        viewModel.user.observe(viewLifecycleOwner) { user ->
            if (_binding == null || !isAdded) return@observe

            // Hentikan animasi refresh setelah data user diterima
            binding.swipeRefreshLayout.isRefreshing = false

            user?.let {
                // Perbarui UI dan simpan data terbaru ke cache
                updateUserUI(it)
                preferencesManager.saveUserName(it.name)
                preferencesManager.saveProfilePhotoUrl(it.profilePhotoPath)
            }
        }
    }

    private fun observeScheduleViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                scheduleViewModel.upcomingSchedules.collect { resource ->
                    if (resource !is Resource.Loading) {
                        binding.swipeRefreshLayout.isRefreshing = false
                    }

                    when (resource) {
                        is Resource.Loading -> {
                            // Opsional: Tampilkan shimmer/loading indicator khusus section jadwal
                        }
                        is Resource.Success -> {
                            val allSchedules = resource.data ?: emptyList()

                            _binding?.apply {
                                if (allSchedules.isEmpty()) {
                                    // KONDISI 1: Tidak ada jadwal (Empty State)
                                    layoutUpcomingScheduleSection.visibility = View.GONE
                                    layoutEmptySchedule.visibility = View.VISIBLE
                                } else {
                                    // KONDISI 2: Ada jadwal
                                    layoutUpcomingScheduleSection.visibility = View.VISIBLE
                                    layoutEmptySchedule.visibility = View.GONE

                                    // LOGIKA LIMIT 5 ITEM
                                    // 1. Urutkan berdasarkan tanggal (opsional, jaga-jaga jika API acak)
                                    // 2. Ambil 5 item pertama (.take(5))
                                    val limitedSchedules = allSchedules
                                        .sortedBy { it.scheduleDate } // Pastikan urut dari yang terdekat
                                        .take(2)

                                    scheduleAdapter.submitList(limitedSchedules)
                                }
                            }
                        }
                        is Resource.Error -> {
                            Log.e(TAG, "Error upcoming schedules: ${resource.message}")
                            // Jika error, anggap kosong atau tampilkan pesan error (di sini saya sembunyikan list)
                            _binding?.layoutUpcomingScheduleSection?.visibility = View.GONE
                            _binding?.layoutEmptySchedule?.visibility = View.VISIBLE
                        }
                    }
                }
            }
        }
    }

    // PERBAIKAN: Fungsi untuk menampilkan data dari cache saat UI pertama kali dibuat
    private fun setupInitialDataFromCache() {
        binding.tvGreeting.text = "Hi, ${preferencesManager.getUserName() ?: "Pengguna"}"
        loadProfileImage(preferencesManager.getProfilePhotoUrl())
    }

    // PERBAIKAN: Satu fungsi terpusat untuk update UI terkait user
    private fun updateUserUI(user: User) {
        binding.tvGreeting.text = "Hi, ${user.name ?: "Pengguna"}"
        // PERBAIKAN: Gunakan `profilePhotoUrl` yang benar dari model User
        loadProfileImage(user.profilePhotoPath)
    }

    // PERBAIKAN: Satu fungsi sederhana untuk memuat gambar dengan Glide
    // PERBAIKAN: Satu fungsi sederhana untuk memuat gambar dengan Glide
    private fun loadProfileImage(url: String?) {
        if (!isAdded) return // Pastikan fragment masih terpasang

        Glide.with(this)
            .load(url)
            .signature(ObjectKey(preferencesManager.getPhotoSignature().toString()))
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .placeholder(R.drawable.profile)
            .error(R.drawable.profile)
            .circleCrop()
            .dontAnimate() // Cegah kedip
            .into(binding.ivHomeProfileImage)
    }

    // --- KODE DUMMY UNTUK TES UI (NANTI HAPUS) ---
    private fun createDummyScheduleList(): List<Schedule> {
        return listOf(
            Schedule(
                id = 1, // DIUBAH: Menjadi Int
                title = "Tes: Imunisasi Balita",
                description = "Ini adalah deskripsi tes untuk UI. <p>Tag HTML akan dihapus.</p>",
                location = "Posyandu Mawar (Tes)",
                scheduleDate = "2025-11-20T09:00:00Z", // Format ISO 8601
                targetAudience = "Ibu & Balita",
                createdAt = "", // DITAMBAHKAN: Memenuhi model
                updatedAt = ""  // DITAMBAHKAN: Memenuhi model
            ),
            Schedule(
                id = 2, // DIUBAH: Menjadi Int
                title = "Tes: Cek Kesehatan Lansia",
                description = "Deskripsi tes kedua untuk cek horizontal scrolling.",
                location = "Kantor Desa (Tes)",
                scheduleDate = "2025-11-22T10:30:00Z",
                targetAudience = "Lansia",
                createdAt = "", // DITAMBAHKAN: Memenuhi model
                updatedAt = ""  // DITAMBAHKAN: Memenuhi model
            )
        )
    }
    // --- AKHIR KODE DUMMY ---

    override fun onResume() {
        super.onResume()
        // Muat ulang data setiap kali fragment kembali aktif untuk memastikan data selalu fresh
        viewModel.loadInitialData()
        scheduleViewModel.refreshUpcomingSchedules()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Hentikan proses Glide yang berjalan dan bersihkan referensi binding
        if (isAdded) {
            Glide.with(this).clear(binding.ivHomeProfileImage)
        }
        _binding = null
    }
}