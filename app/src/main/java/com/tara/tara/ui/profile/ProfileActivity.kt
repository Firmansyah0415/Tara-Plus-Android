package com.tara.tara.ui.profile

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.bumptech.glide.Glide
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointBackward
import com.google.android.material.datepicker.MaterialDatePicker
import com.tara.tara.R
import com.tara.tara.data.model.User
import com.tara.tara.databinding.ActivityProfileBinding
import com.tara.tara.util.Resource
import com.tara.tara.viewmodel.profile.ProfileViewModel
import dagger.hilt.android.AndroidEntryPoint
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.getValue
import com.bumptech.glide.signature.ObjectKey
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.tara.tara.util.PreferencesManager
import javax.inject.Inject

@AndroidEntryPoint
class ProfileActivity : AppCompatActivity() {

    // 1. Tambahkan injeksi PreferencesManager
    @Inject
    lateinit var preferencesManager: PreferencesManager
    private lateinit var binding: ActivityProfileBinding
    private val viewModel: ProfileViewModel by viewModels()
    private var currentUser: User? = null
    private var selectedImageUri: Uri? = null

    private val displayDateFormat = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
    private val serverDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    private var isEditMode = false


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupStatusBar()
        setupUI()
        setupGenderSpinner()
        observeViewModel()
        setEditMode(false)
        viewModel.loadUserProfile()
    }

    private fun setupStatusBar() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = getColor(R.color.primary)
        WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = true
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { view, insets ->
            val statusBarInsets = insets.getInsets(WindowInsetsCompat.Type.statusBars())
            view.setPadding(view.paddingLeft, statusBarInsets.top, view.paddingRight, view.paddingBottom)
            insets
        }
    }

    private fun setupUI() {
        binding.apply {
            // Tombol Back Toolbar
            toolbar.setNavigationOnClickListener {
                if (isEditMode) {
                    // Jika sedang edit lalu tekan back, batalkan edit
                    setEditMode(false)
                    currentUser?.let { displayUserProfile(it) }
                } else {
                    onBackPressedDispatcher.onBackPressed()
                }
            }

            // Tombol Icon Edit di Toolbar
            btnEditProfileIcon.setOnClickListener {
                setEditMode(true)
            }

            // Tombol Ganti Foto
            btnChangePhoto.setOnClickListener { checkPermissionsAndPickImage() }

            // Input Tanggal
            etBirthDate.setOnClickListener {
                if (isEditMode) showDatePicker()
            }

            // Tombol Simpan
            btnSave.setOnClickListener { saveProfile() }

            // Tombol Batal (Di bawah)
            btnCancel.setOnClickListener {
                setEditMode(false)
                // Reset data ke data awal (batalkan perubahan teks)
                currentUser?.let { displayUserProfile(it) }
            }
        }
    }

    // Fungsi Utama untuk Mengganti Mode
    // Fungsi Utama untuk Mengganti Mode
    private fun setEditMode(enable: Boolean) {
        isEditMode = enable
        binding.apply {
            // 1. Atur Visibilitas Tombol
            val visibility = if (enable) View.VISIBLE else View.GONE
            btnSave.visibility = visibility
            btnCancel.visibility = visibility
            btnChangePhoto.visibility = visibility

            // Icon edit di toolbar
            btnEditProfileIcon.visibility = if (enable) View.GONE else View.VISIBLE

            // 2. Atur Edit Text
            val textInputs = listOf(etName, etEmail, etPhone, etAddress)
            textInputs.forEach { it.isEnabled = enable }

            // 3. Date Picker
            etBirthDate.isEnabled = enable
            etBirthDate.isClickable = enable
            etBirthDate.isFocusable = false

            // 4. KHUSUS SPINNER GENDER (LOGIC UI/UX)
            spinnerGender.isEnabled = enable

            if (enable) {
                // --- MODE EDIT ---
                // Kembalikan warna teks jadi hitam/normal
                // Gunakan ContextCompat agar aman di semua versi Android
                val colorPrimaryText = ContextCompat.getColor(this@ProfileActivity, R.color.text_primary)
                // Jika R.color.text_primary tidak ada, ganti dengan R.color.black atau android.R.color.black
                spinnerGender.setTextColor(colorPrimaryText)

                // Pasang adapter lagi agar dropdown muncul
                setupGenderSpinner()

                // Fokus ke nama biar user langsung notice
                etName.requestFocus()
            } else {
                // --- MODE VIEW ---
                // Hapus adapter biar dropdown GAK BISA muncul
                spinnerGender.setAdapter(null)

                // Ubah warna jadi abu-abu biar kelihatan disabled
                val colorDisabled = ContextCompat.getColor(this@ProfileActivity, android.R.color.darker_gray)
                spinnerGender.setTextColor(colorDisabled)
            }
        }
    }

    private fun setupGenderSpinner() {
        val genders = resources.getStringArray(R.array.genders)
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, genders)
        binding.spinnerGender.setAdapter(adapter)
    }

    private fun observeViewModel() {
        // PERBAIKAN: Gunakan 'userResult' sesuai dengan ViewModel
        viewModel.userResult.observe(this) { result ->
            when (result) {
                is Resource.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.contentLayout.visibility = View.GONE
                }
                is Resource.Success -> {
                    binding.progressBar.visibility = View.GONE
                    binding.contentLayout.visibility = View.VISIBLE
                    // Data pengguna ada di dalam 'result.data'
                    result.data?.let { displayUserProfile(it) }
                }
                is Resource.Error -> {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                }
            }
        }

        viewModel.updateResult.observe(this) { result ->
            when (result) {
                is Resource.Loading -> {
                    binding.btnSave.isEnabled = false
                    binding.btnSave.text = "Menyimpan..."
                }
                is Resource.Success -> {
                    binding.btnSave.isEnabled = true
                    binding.btnSave.text = "Simpan"
                    Toast.makeText(this, result.data?.message ?: "Profil berhasil diperbarui", Toast.LENGTH_SHORT).show()

                    // 2. SIMPAN SIGNATURE BARU KE CACHE SAAT UPDATE BERHASIL
                    preferencesManager.savePhotoSignature(System.currentTimeMillis())

                    viewModel.loadUserProfile()
                    setEditMode(false)
                }
                is Resource.Error -> {
                    binding.btnSave.isEnabled = true
                    binding.btnSave.text = "Simpan"
                    Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun displayUserProfile(user: User) {
        currentUser = user
        binding.apply {
            etName.setText(user.name)
            etEmail.setText(user.email)
            etPhone.setText(user.phone)
            etAddress.setText(user.address)

            if (!user.dateOfBirth.isNullOrEmpty()) {
                try {
                    val date = serverDateFormat.parse(user.dateOfBirth)
                    etBirthDate.setText(displayDateFormat.format(date!!))
                } catch (e: Exception) {
                    etBirthDate.setText(user.dateOfBirth)
                }
            }

            setupGenderSpinner()

            val genders = resources.getStringArray(R.array.genders)
            val genderPosition = genders.indexOf(user.gender)
            if (genderPosition >= 0) {
                spinnerGender.setText(genders[genderPosition], false)
            } else {
                spinnerGender.setText(user.gender, false)
            }

            // 3. TERAPKAN SIGNATURE DAN DISK CACHE KE GLIDE
            Glide.with(this@ProfileActivity)
                .load(user.profilePhotoPath)
                .signature(ObjectKey(preferencesManager.getPhotoSignature().toString()))
                .diskCacheStrategy(DiskCacheStrategy.ALL) // Simpan secara utuh di lokal
                .placeholder(R.drawable.profile)
                .error(R.drawable.profile)
                .circleCrop()
                .dontAnimate() // Mencegah UI berkedip (flicker) saat load dari cache
                .into(ivProfilePhoto)

            if (!isEditMode) {
                spinnerGender.isEnabled = false
                spinnerGender.setAdapter(null) // Kunci agar tidak bisa dropdown
            }
        }
    }


    // 1. Launcher untuk HP Baru (Android 13+) - Photo Picker
    private val pickMediaLauncher = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            // Penting: Beri izin baca permanen ke URI ini (untuk API baru)
            val flag = Intent.FLAG_GRANT_READ_URI_PERMISSION
            try {
                contentResolver.takePersistableUriPermission(it, flag)
            } catch (e: SecurityException) {
                e.printStackTrace()
            }

            Glide.with(this)
                .load(it)
                .circleCrop()
                .into(binding.ivProfilePhoto)
        }
    }

    // 2. Launcher untuk HP Lama (Android 12 ke bawah) - Galeri Biasa
    private val galleryLauncherLegacy = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            Glide.with(this).load(it).circleCrop().into(binding.ivProfilePhoto)
        }
    }

    // 3. Logic Cerdas Pemilihan Metode
    private fun checkPermissionsAndPickImage() {
        // CEK VERSI ANDROID
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pickMediaLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))

        } else {
            val permission = Manifest.permission.READ_EXTERNAL_STORAGE
            when {
                ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED -> {
                    galleryLauncherLegacy.launch("image/*")
                }
                shouldShowRequestPermissionRationale(permission) -> {
                    Toast.makeText(this, "Aplikasi butuh izin akses penyimpanan untuk mengambil foto profil", Toast.LENGTH_LONG).show()
                    permissionLauncher.launch(permission)
                }
                else -> {
                    permissionLauncher.launch(permission)
                }
            }
        }
    }

    // Update permission launcher untuk handle respon izin di HP Lama
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            galleryLauncherLegacy.launch("image/*")
        } else {
            Toast.makeText(this, "Izin galeri ditolak", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showDatePicker() {
        // Pastikan hanya bisa diklik saat Edit Mode
        if (!isEditMode) return

        // 1. Batasan (Constraints): Hanya boleh pilih hari ini atau masa lalu
        val constraintsBuilder = CalendarConstraints.Builder()
            .setValidator(DateValidatorPointBackward.now())

        // 2. Tentukan tanggal awal yang terpilih (jika ada)
        var selectedDateInMillis = MaterialDatePicker.todayInUtcMilliseconds()
        val currentText = binding.etBirthDate.text.toString()

        if (currentText.isNotEmpty()) {
            try {
                // Parse tanggal dari EditText untuk dijadikan default selection
                // Kita perlu hati-hati karena MaterialDatePicker menggunakan UTC
                val date = displayDateFormat.parse(currentText)
                if (date != null) {
                    // Konversi ke UTC agar pas di kalender Material
                    val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
                    calendar.time = date
                    selectedDateInMillis = calendar.timeInMillis
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // 3. Build Material Date Picker
        val datePicker = MaterialDatePicker.Builder.datePicker()
            .setTitleText("Pilih Tanggal Lahir")
            .setSelection(selectedDateInMillis)
            .setCalendarConstraints(constraintsBuilder.build())
            .setTheme(R.style.ThemeOverlay_App_DatePicker) // Opsional: Custom Theme jika perlu
            .build()

        // 4. Handle hasil pilihan
        datePicker.addOnPositiveButtonClickListener { selection ->
            // 'selection' adalah timestamp dalam UTC.
            // Kita perlu mengonversinya agar tidak bergeser hari karena perbedaan zona waktu.
            val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
            calendar.timeInMillis = selection

            // Format tanggal dan set ke EditText
            binding.etBirthDate.setText(displayDateFormat.format(calendar.time))
        }

        // 5. Tampilkan Dialog
        datePicker.show(supportFragmentManager, "BIRTH_DATE_PICKER")
    }

    private fun saveProfile() {
        val name = binding.etName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()
        val address = binding.etAddress.text.toString().trim()
        val gender = binding.spinnerGender.text.toString()
        val birthDateText = binding.etBirthDate.text.toString()

        if (name.isEmpty()) {
            binding.etName.error = "Nama wajib diisi"
            return
        }

        val birthDateForServer = try {
            val date = displayDateFormat.parse(birthDateText)
            serverDateFormat.format(date!!)
        } catch (e: Exception) {
            currentUser?.dateOfBirth ?: ""
        }

        viewModel.updateProfile(
            name = name,
            email = email,
            phone = phone,
            address = address,
            gender = gender,
            dateOfBirth = birthDateForServer,
            photoUri = selectedImageUri
        )
    }
}