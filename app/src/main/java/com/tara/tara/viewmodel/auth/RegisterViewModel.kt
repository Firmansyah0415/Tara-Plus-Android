package com.tara.tara.viewmodel.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tara.tara.data.model.AuthResponse
import com.tara.tara.data.repository.AuthRepository
import com.tara.tara.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _registerResult = MutableLiveData<Resource<AuthResponse>>()
    val registerResult: LiveData<Resource<AuthResponse>> = _registerResult

    // LiveData untuk menampung nilai dari setiap input
    private val _name = MutableLiveData<String>()
    private val _phone = MutableLiveData<String>()
    private val _dateOfBirth = MutableLiveData<String>()
    private val _gender = MutableLiveData<String>()
    private val _address = MutableLiveData<String>()
    private val _password = MutableLiveData<String>()
    private val _passwordConfirmation = MutableLiveData<String>()

    // LiveData untuk menampung pesan error untuk setiap input
    private val _nameError = MutableLiveData<String?>()
    val nameError: LiveData<String?> = _nameError

    private val _phoneError = MutableLiveData<String?>()
    val phoneError: LiveData<String?> = _phoneError

    private val _dateOfBirthError = MutableLiveData<String?>()
    val dateOfBirthError: LiveData<String?> = _dateOfBirthError

    private val _genderError = MutableLiveData<String?>()
    val genderError: LiveData<String?> = _genderError

    private val _addressError = MutableLiveData<String?>()
    val addressError: LiveData<String?> = _addressError

    private val _passwordError = MutableLiveData<String?>()
    val passwordError: LiveData<String?> = _passwordError

    private val _passwordConfirmationError = MutableLiveData<String?>()
    val passwordConfirmationError: LiveData<String?> = _passwordConfirmationError


    // Fungsi untuk memperbarui data dan menghapus error saat pengguna mengetik
    fun setName(name: String) {
        _name.value = name
        if (_nameError.value != null) _nameError.value = null
    }

    fun setPhone(phone: String) {
        _phone.value = phone
        if (_phoneError.value != null) _phoneError.value = null
    }

    fun setDateOfBirth(date: String) {
        _dateOfBirth.value = date
        if (_dateOfBirthError.value != null) _dateOfBirthError.value = null
    }

    fun setGender(gender: String) {
        _gender.value = gender
        if (_genderError.value != null) _genderError.value = null
    }

    fun setAddress(address: String) {
        _address.value = address
        if (_addressError.value != null) _addressError.value = null
    }

    fun setPassword(password: String) {
        _password.value = password
        if (_passwordError.value != null) _passwordError.value = null
    }

    fun setPasswordConfirmation(passwordConfirmation: String) {
        _passwordConfirmation.value = passwordConfirmation
        if (_passwordConfirmationError.value != null) _passwordConfirmationError.value = null
    }

    // Fungsi untuk menjalankan registrasi dengan validasi di dalamnya
    fun register() {
        val nameValue = _name.value
        val phoneValue = _phone.value
        val dateOfBirthValue = _dateOfBirth.value
        val genderValue = _gender.value
        val addressValue = _address.value
        val passwordValue = _password.value
        val passwordConfirmationValue = _passwordConfirmation.value
        var isDataValid = true

        // Validasi setiap field
        if (nameValue.isNullOrBlank()) {
            _nameError.value = "Nama lengkap harus diisi"
            isDataValid = false
        }
        if (phoneValue.isNullOrBlank()) {
            _phoneError.value = "Nomor telepon harus diisi"
            isDataValid = false
        } else if (phoneValue.length < 10) {
            _phoneError.value = "Nomor telepon minimal 10 karakter"
            isDataValid = false
        }
        if (dateOfBirthValue.isNullOrBlank()) {
            _dateOfBirthError.value = "Tanggal lahir harus diisi"
            isDataValid = false
        }
        if (genderValue.isNullOrBlank()) {
            _genderError.value = "Jenis kelamin harus dipilih"
            isDataValid = false
        }
        if (addressValue.isNullOrBlank()) {
            _addressError.value = "Alamat harus diisi"
            isDataValid = false
        }
        if (passwordValue.isNullOrBlank()) {
            _passwordError.value = "Password harus diisi"
            isDataValid = false
        } else if (passwordValue.length < 8) {
            _passwordError.value = "Password minimal 8 karakter"
            isDataValid = false
        }
        if (passwordConfirmationValue.isNullOrBlank()) {
            _passwordConfirmationError.value = "Konfirmasi password harus diisi"
            isDataValid = false
        } else if (passwordConfirmationValue != passwordValue) {
            _passwordConfirmationError.value = "Password tidak cocok"
            isDataValid = false
        }

        // Hentikan proses jika ada data yang tidak valid
        if (!isDataValid) {
            return
        }

        // Lanjutkan ke repository jika semua data valid
        viewModelScope.launch {
            authRepository.register(
                name = nameValue!!,
                phone = phoneValue!!,
                dateOfBirth = dateOfBirthValue!!,
                gender = genderValue!!,
                address = addressValue!!,
                password = passwordValue!!,
                passwordConfirmation = passwordConfirmationValue!!
            ).collect { result ->
                _registerResult.value = result
            }
        }
    }
}