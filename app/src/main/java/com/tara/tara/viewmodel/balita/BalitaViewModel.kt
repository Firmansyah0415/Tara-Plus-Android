package com.tara.tara.viewmodel.balita

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tara.tara.data.model.Balita
import com.tara.tara.data.repository.BalitaRepository
import com.tara.tara.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.text.ifEmpty

@HiltViewModel
class BalitaViewModel @Inject constructor(
    private val repository: BalitaRepository
) : ViewModel() {

    private val _balitas = MutableStateFlow<Resource<List<Balita>>>(Resource.Loading())
    val balitas: StateFlow<Resource<List<Balita>>> = _balitas.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Variabel state untuk pagination
    private var currentPage = 1
    private var isLastPage = false
    private var isLoading = false

    init {
        // Panggil fetchBalitas saat ViewModel dibuat
        fetchBalitas(isRefresh = true)
    }

    // DIUBAH: Fungsi ini sekarang memanggil fetchBalitas
    fun loadBalitas(refresh: Boolean = false) {
        fetchBalitas(isRefresh = refresh)
    }

    // DIUBAH: Fungsi ini sekarang memanggil fetchBalitas
    fun searchBalitas(query: String) {
        _searchQuery.value = query
        fetchBalitas(isRefresh = true) // Setiap pencarian baru adalah refresh
    }

    // BARU: Fungsi untuk memuat halaman selanjutnya
    fun loadMoreBalitas() {
        fetchBalitas(isRefresh = false)
    }

    // BARU: Logika utama untuk mengambil data
    private fun fetchBalitas(isRefresh: Boolean) {
        // Inilah "gerbang"-nya. Hentikan jika sedang loading atau sudah di halaman terakhir.
        if (isLoading || (isLastPage && !isRefresh)) return

        // Jika ini refresh (pencarian baru atau swipe), reset state
        if (isRefresh) {
            currentPage = 1
            isLastPage = false
        }

        viewModelScope.launch {
            isLoading = true // Kunci gerbangnya
            // Tampilkan loading utama hanya saat refresh/panggilan pertama
            if (isRefresh) {
                _balitas.value = Resource.Loading()
            }

            repository.getBalitas(
                page = currentPage,
                search = _searchQuery.value.ifEmpty { null }
            ).collect { resource ->
                when (resource) {
                    is Resource.Success -> {
                        val response = resource.data!!
                        // Cek apakah ini halaman terakhir
                        isLastPage = response.meta.currentPage >= response.meta.lastPage

                        // Ambil daftar yang sudah ada
                        val currentList = if (isRefresh) emptyList() else (_balitas.value as? Resource.Success)?.data ?: emptyList()
                        // Gabungkan daftar lama dengan yang baru
                        val newList = currentList + response.data

                        _balitas.value = Resource.Success(newList)
                        currentPage++ // Naikkan nomor halaman untuk panggilan berikutnya
                    }
                    is Resource.Error -> {
                        _balitas.value = Resource.Error(resource.message ?: "Terjadi kesalahan")
                    }
                    is Resource.Loading -> {
                        // Tidak perlu melakukan apa-apa di sini
                    }
                }
            }
            isLoading = false // Buka kembali gerbangnya
        }
    }
}