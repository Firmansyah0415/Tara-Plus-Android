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
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _loginResult = MutableLiveData<Resource<AuthResponse>>()
    val loginResult: LiveData<Resource<AuthResponse>> = _loginResult

    private val _phone = MutableLiveData<String>()
    val phone: LiveData<String> = _phone

    private val _password = MutableLiveData<String>()
    val password: LiveData<String> = _password

//    private val _isFormValid = MutableLiveData<Boolean>()
//    val isFormValid: LiveData<Boolean> = _isFormValid

    // --- PERUBAHAN 1: Tambahkan LiveData untuk pesan error ---
    private val _phoneError = MutableLiveData<String?>()
    val phoneError: LiveData<String?> = _phoneError

    private val _passwordError = MutableLiveData<String?>()
    val passwordError: LiveData<String?> = _passwordError
    // ---------------------------------------------------------

    fun setPhone(phone: String) {
        _phone.value = phone
        // Hapus error saat pengguna mulai mengetik
        if (_phoneError.value != null) {
            _phoneError.value = null
        }
//        validateForm()
    }

    fun setPassword(password: String) {
        _password.value = password
        // Hapus error saat pengguna mulai mengetik
        if (_passwordError.value != null) {
            _passwordError.value = null
        }
//        validateForm()
    }

//    private fun validateForm() {
//        val phoneValue = _phone.value
//        val passwordValue = _password.value
//
//        _isFormValid.value = !phoneValue.isNullOrEmpty() &&
//                !passwordValue.isNullOrEmpty() &&
//                phoneValue.length >= 10 &&
//                passwordValue.length >= 8
//    }

    // --- PERUBAHAN 2: Modifikasi total fungsi login untuk validasi saat diklik ---
    fun login() {
        val phoneValue = _phone.value
        val passwordValue = _password.value
        var isDataValid = true

        // Validasi Nomor Telepon
        if (phoneValue.isNullOrBlank()) {
            _phoneError.value = "Nomor telepon harus diisi"
            isDataValid = false
        } else if (phoneValue.length < 10) {
            _phoneError.value = "Nomor telepon minimal 10 karakter"
            isDataValid = false
        }

        // Validasi Password
        if (passwordValue.isNullOrBlank()) {
            _passwordError.value = "Password harus diisi"
            isDataValid = false
        } else if (passwordValue.length < 8) {
            _passwordError.value = "Password minimal 8 karakter"
            isDataValid = false
        }

        // Jika data tidak valid, hentikan proses
        if (!isDataValid) {
            return
        }

        // Jika valid, lanjutkan proses login ke server
        viewModelScope.launch {
            // Gunakan non-null assertion (!!) karena sudah divalidasi tidak null
            authRepository.login(phoneValue!!, passwordValue!!).collect { result ->
                _loginResult.value = result
            }
        }
    }
}