package com.tara.tara.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.bumptech.glide.Glide
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.tara.tara.R
import com.tara.tara.data.model.User
import com.tara.tara.databinding.FragmentProfileBinding
import com.tara.tara.ui.about.AboutActivity
import com.tara.tara.ui.login.LoginActivity
import com.tara.tara.ui.password.ChangePasswordActivity
import com.tara.tara.util.PreferencesManager
import com.tara.tara.util.Resource
import com.tara.tara.viewmodel.profile.ProfileViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import com.bumptech.glide.signature.ObjectKey
import com.bumptech.glide.load.engine.DiskCacheStrategy

@AndroidEntryPoint
class ProfileFragment : Fragment() {

    @Inject
    lateinit var preferencesManager: PreferencesManager

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfileViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupUI()
        // Tampilkan data awal dari cache untuk respon cepat
        setupInitialDataFromCache()
        // Amati perubahan data dari ViewModel
        observeViewModel()
        // Minta ViewModel untuk memuat data terbaru dari server
        viewModel.loadUserProfile()
    }

    private fun setupUI() {
        binding.apply {
            btnMyProfile.setOnClickListener {
                startActivity(Intent(context, ProfileActivity::class.java))
            }

            btnChangePassword.setOnClickListener {
                startActivity(Intent(context, ChangePasswordActivity::class.java))
            }

            btnAbout.setOnClickListener {
                startActivity(Intent(context, AboutActivity::class.java))
            }

            btnLogout.setOnClickListener {
                showLogoutConfirmation()
            }
        }
    }

    private fun showLogoutConfirmation() {
        // 1. Warnai Icon
        val icon = androidx.core.content.ContextCompat.getDrawable(requireContext(), R.drawable.ic_logout)
        icon?.setTint(androidx.core.content.ContextCompat.getColor(requireContext(), R.color.primary)) // atau warna secondary

        // 2. Buat Dialog
        val dialog = MaterialAlertDialogBuilder(requireContext(), R.style.Theme_App_Dialog_Logout)
            .setIcon(icon)
            .setTitle("Konfirmasi Keluar")
            .setMessage("Apakah Anda yakin ingin keluar dari akun ini?")
            .setPositiveButton("Keluar") { _, _ ->
                viewModel.logout()
            }
            .setNegativeButton("Batal", null)
            .show() // Tampilkan dulu

        // 3. SIHIR TAMBAHAN: Ubah warna tombol "Keluar" jadi MERAH
        // PENTING: Kode ini wajib ditaruh SETELAH .show()
        dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
            .setTextColor(androidx.core.content.ContextCompat.getColor(requireContext(), android.R.color.holo_red_dark))
    }

    private fun observeViewModel() {
        // Observer untuk data user
        viewModel.user.observe(viewLifecycleOwner) { user ->
            if (_binding == null || !isAdded) return@observe

            user?.let {
                updateUI(it)
                // Simpan data terbaru ke cache
                preferencesManager.saveUserName(it.name)
                preferencesManager.savePhoneNumber(it.phone)
                preferencesManager.saveProfilePhotoUrl(it.profilePhotoPath)
            }
        }

        // Observer untuk proses logout
        viewModel.logoutResult.observe(viewLifecycleOwner) { result ->
            if (_binding == null || !isAdded) return@observe

            when (result) {
                is Resource.Loading -> {
                    binding.btnLogout.isEnabled = false
                    binding.btnLogout.text = "Keluar..." // Memberi feedback visual
                }
                is Resource.Success -> {
                    binding.btnLogout.isEnabled = true
                    Toast.makeText(context, "Berhasil keluar", Toast.LENGTH_SHORT).show()

                    val intent = Intent(context, LoginActivity::class.java)
                    // Flags ini penting agar user tidak bisa back ke halaman profil setelah logout
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)

                    requireActivity().finish()
                }
                is Resource.Error -> {
                    binding.btnLogout.isEnabled = true
                    binding.btnLogout.text = "Keluar" // Kembalikan teks tombol
                    Toast.makeText(context, result.message ?: "Gagal logout", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    // Tampilkan data dari SharedPreferences saat UI pertama kali dibuat
    private fun setupInitialDataFromCache() {
        binding.tvUserName.text = preferencesManager.getUserName() ?: "Nama Pengguna"
        // Menggunakan loadProfileImage sederhana agar kode lebih bersih
        loadProfileImage(preferencesManager.getProfilePhotoUrl())
    }

    private fun updateUI(user: User) {
        binding.tvUserName.text = user.name ?: "Nama Pengguna"
        loadProfileImage(user.profilePhotoPath)
    }

    // Fungsi memuat gambar (Simpel & Efektif)
    private fun loadProfileImage(url: String?) {
        if (!isAdded || _binding == null) return

        Glide.with(this)
            .load(url)
            .signature(ObjectKey(preferencesManager.getPhotoSignature().toString()))
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .placeholder(R.drawable.profile)
            .error(R.drawable.profile)
            .circleCrop()
            .dontAnimate() // Cegah kedip
            .into(binding.ivProfileImage)
    }

    override fun onResume() {
        super.onResume()
        // Refresh data ketika kembali ke fragment
        if (_binding != null) {
            setupInitialDataFromCache()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}