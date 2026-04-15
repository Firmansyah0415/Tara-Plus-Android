package com.tara.tara.ui.register

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.widget.addTextChangedListener
import com.google.android.material.datepicker.MaterialDatePicker
import com.tara.tara.R
import com.tara.tara.databinding.ActivityRegisterBinding
import com.tara.tara.ui.login.LoginActivity
import com.tara.tara.util.Resource
import com.tara.tara.viewmodel.auth.RegisterViewModel
import dagger.hilt.android.AndroidEntryPoint
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.getValue

@AndroidEntryPoint
class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val viewModel: RegisterViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Pengaturan UI (status bar, dll) tetap sama
        setupTransparentStatusBar()
        playAnimation()
        setupInputFields()
        setupButtons()
        observeViewModel()
    }

    private fun setupTransparentStatusBar() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = getColor(R.color.primary)
        WindowInsetsControllerCompat(window, window.decorView)
            .isAppearanceLightStatusBars = true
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
    }

    private fun playAnimation() {

        val title = ObjectAnimator.ofFloat(binding.tvLogin, View.ALPHA, 1f).setDuration(100)
        val message =
            ObjectAnimator.ofFloat(binding.tvLoginMessage, View.ALPHA, 1f).setDuration(100)
        val nameEditTextLayout =
            ObjectAnimator.ofFloat(binding.tilName, View.ALPHA, 1f).setDuration(100)
        val phoneEditTextLayout =
            ObjectAnimator.ofFloat(binding.tilPhoneNumber, View.ALPHA, 1f).setDuration(100)
        val dateGenderLayout =
            ObjectAnimator.ofFloat(binding.llDateAndGender, View.ALPHA, 1f).setDuration(100)
        val address =
            ObjectAnimator.ofFloat(binding.tilAddress, View.ALPHA, 1f).setDuration(100)
        val passwordEditTextLayout =
            ObjectAnimator.ofFloat(binding.tilPassword, View.ALPHA, 1f).setDuration(100)
        val passConfirmEditTextLayout =
            ObjectAnimator.ofFloat(binding.tilPasswordConfirmation, View.ALPHA, 1f).setDuration(100)
        val register =
            ObjectAnimator.ofFloat(binding.btnRegister, View.ALPHA, 1f).setDuration(100)
        val loginInfo =
            ObjectAnimator.ofFloat(binding.infoRegis, View.ALPHA, 1f).setDuration(100)

        AnimatorSet().apply {
            playSequentially(
                title,
                message,
                nameEditTextLayout,
                phoneEditTextLayout,
                dateGenderLayout,
                address,
                passwordEditTextLayout,
                passConfirmEditTextLayout,
                register,
                loginInfo
            )
            startDelay = 100
        }.start()
    }

    private fun setupInputFields() {
        val genders = resources.getStringArray(R.array.genders)
        val genderAdapter = ArrayAdapter(this, R.layout.list_item_gender, genders)
        (binding.autoCompleteTextViewGender as? AutoCompleteTextView)?.setAdapter(genderAdapter)

        binding.etDateOfBirth.setOnClickListener {
            showDatePicker()
        }

        binding.etName.addTextChangedListener { viewModel.setName(it.toString()) }
        binding.etPhoneNumber.addTextChangedListener { viewModel.setPhone(it.toString()) }
        binding.etAddress.addTextChangedListener { viewModel.setAddress(it.toString()) }
        binding.autoCompleteTextViewGender.addTextChangedListener { viewModel.setGender(it.toString()) }
        binding.etPassword.addTextChangedListener { viewModel.setPassword(it.toString()) }
        binding.etPasswordConfirmation.addTextChangedListener { viewModel.setPasswordConfirmation(it.toString()) }
    }

    private fun setupButtons() {
        binding.btnRegister.setOnClickListener {
            viewModel.register()
        }
        binding.tvRegister.setOnClickListener {
            navigateToLogin()
        }
    }

    private fun observeViewModel() {
        // HAPUS OBSERVER isFormValid

        // Tambahkan observer untuk setiap pesan error
        viewModel.nameError.observe(this) { error -> binding.tilName.error = error }
        viewModel.phoneError.observe(this) { error -> binding.tilPhoneNumber.error = error }
        viewModel.dateOfBirthError.observe(this) { error -> binding.tilDateOfBirth.error = error }
        viewModel.genderError.observe(this) { error -> binding.tilGender.error = error }
        viewModel.addressError.observe(this) { error -> binding.tilAddress.error = error }
        viewModel.passwordError.observe(this) { error -> binding.tilPassword.error = error }
        viewModel.passwordConfirmationError.observe(this) { error -> binding.tilPasswordConfirmation.error = error }

        // Observer untuk hasil registrasi
        viewModel.registerResult.observe(this) { result ->
            when (result) {
                is Resource.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.btnRegister.isEnabled = false
                    binding.btnRegister.text = "Memproses..."
                }
                is Resource.Success -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnRegister.isEnabled = true
                    binding.btnRegister.text = "Daftar"
                    Toast.makeText(this, "Registrasi berhasil, silakan login.", Toast.LENGTH_LONG).show()
                    navigateToLogin()
                }
                is Resource.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnRegister.isEnabled = true
                    binding.btnRegister.text = "Daftar"
                    Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun showDatePicker() {
        val datePicker = MaterialDatePicker.Builder.datePicker()
            .setTitleText("Pilih Tanggal Lahir")
            .build()

        datePicker.addOnPositiveButtonClickListener { selection ->
            val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
            calendar.timeInMillis = selection

            val displayFormat = SimpleDateFormat("d MMMM yyyy", Locale("id", "ID"))
            val displayDate = displayFormat.format(calendar.time)
            binding.etDateOfBirth.setText(displayDate)

            val apiFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val apiDate = apiFormat.format(calendar.time)
            viewModel.setDateOfBirth(apiDate)
        }
        datePicker.show(supportFragmentManager, "DATE_PICKER")
    }

    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}