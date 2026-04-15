package com.tara.tara.viewmodel.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tara.tara.R
import com.tara.tara.data.model.User
import com.tara.tara.data.repository.UserRepository
import com.tara.tara.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val userRepository: UserRepository // <-- Meminta UserRepository untuk mengambil data user
) : ViewModel() {

    private val _menuItems = MutableLiveData<List<MenuItem>>()
    val menuItems: LiveData<List<MenuItem>> = _menuItems

    // Menambahkan LiveData untuk menampung data user
    private val _user = MutableLiveData<User?>()
    val user: LiveData<User?> = _user

    // Fungsi gabungan yang akan kita panggil dari Fragment
    fun loadInitialData() {
        loadMenuItems()
        loadUserProfile()
    }

    private fun loadMenuItems() {
        val items = listOf(
            MenuItem(1, "Kalkulator Gizi", "Kalkulator gizi badan", R.drawable.ic_tara_calculator, R.color.white),
            MenuItem(2, "Data Balita", "Daftar pengukuran balita", R.drawable.ic_balita, R.color.white),
            MenuItem(3, "Edukasi", "Video edukasi kesehatan", R.drawable.ic_edukasi, R.color.white),
            MenuItem(4, "Resep", "Resep makanan bergizi", R.drawable.ic_resep, R.color.white),
            MenuItem(5, "Jadwal", "Jadwal pemeriksaan", R.drawable.ic_jadwal, R.color.white),
        )
        _menuItems.value = items
    }

    // Fungsi baru untuk mengambil data profil dari repository
    private fun loadUserProfile() {
        viewModelScope.launch {
            userRepository.getUserProfile().collect { result ->
                if (result is Resource.Success) {
                    _user.value = result.data
                }
            }
        }
    }
}

data class MenuItem(
    val id: Int,
    val title: String,
    val description: String,
    val icon: Int,
    val backgroundColor: Int
)