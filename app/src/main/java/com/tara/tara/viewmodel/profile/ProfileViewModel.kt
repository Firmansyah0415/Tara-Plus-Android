package com.tara.tara.viewmodel.profile

import android.content.Context
import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tara.tara.data.model.GenericResponse
import com.tara.tara.data.model.UpdateUserResponse
import com.tara.tara.data.model.User
import com.tara.tara.data.repository.AuthRepository
import com.tara.tara.data.repository.UserRepository
import com.tara.tara.util.Resource
import com.tara.tara.util.uriToFile
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    // KEMBALIKAN KE VERSI INI: LiveData yang berisi Resource<User>
    private val _userResult = MutableLiveData<Resource<User>>()
    val userResult: LiveData<Resource<User>> = _userResult

    // Mengubah tipe data agar sesuai dengan model respons yang baru
    private val _updateResult = MutableLiveData<Resource<UpdateUserResponse>>()
    val updateResult: LiveData<Resource<UpdateUserResponse>> = _updateResult

    private val _uploadImageResult = MutableLiveData<Resource<User>>()
    val uploadImageResult: LiveData<Resource<User>> = _uploadImageResult

    private val _changePasswordResult = MutableLiveData<Resource<GenericResponse>>()
    val changePasswordResult: LiveData<Resource<GenericResponse>> = _changePasswordResult

    private val _logoutResult = MutableLiveData<Resource<Unit>>()
    val logoutResult: LiveData<Resource<Unit>> = _logoutResult

    // TAMBAHKAN LiveData BARU INI: Hanya untuk data User-nya saja
    private val _user = MutableLiveData<User?>()
    val user: LiveData<User?> = _user

    fun loadUserProfile() {
        viewModelScope.launch {
            _userResult.value = Resource.Loading()
            userRepository.getUserProfile().collect { result ->
                _userResult.value = result // Tetap update LiveData Resource

                // Jika berhasil, update juga LiveData User yang baru
                if (result is Resource.Success) {
                    _user.value = result.data
                }
            }
        }
    }

    // ==========================================================
    // PERBAIKAN: Fungsi updateProfile yang baru
    // ==========================================================
    fun updateProfile(
        name: String,
        email: String,
        phone: String,
        address: String,
        gender: String,
        dateOfBirth: String,
        photoUri: Uri? // Uri foto bersifat opsional
    ) {
        viewModelScope.launch {
            _updateResult.value = Resource.Loading()

            // Ubah Uri menjadi File jika ada
            val photoFile = if (photoUri != null) {
                uriToFile(context, photoUri)
            } else {
                null
            }

            // Panggil repository
            userRepository.updateProfile(name, email, phone, address, gender, dateOfBirth, photoFile)
                .collect { result ->
                    _updateResult.value = result
                }
        }
    }

    fun changePassword(currentPassword: String, newPassword: String, confirmPassword: String) {
        viewModelScope.launch {
            userRepository.changePassword(currentPassword, newPassword, confirmPassword)
                .collect { resource ->
                    _changePasswordResult.postValue(resource)
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            _logoutResult.value = Resource.Loading()
            authRepository.logout().collect { result ->
                _logoutResult.value = result
            }
        }
    }
}