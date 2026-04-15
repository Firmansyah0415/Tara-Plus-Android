package com.tara.tara.viewmodel.education

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tara.tara.data.model.Education
import com.tara.tara.data.repository.EducationRepository
import com.tara.tara.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EducationListViewModel @Inject constructor(
    private val educationRepository: EducationRepository
) : ViewModel() {

    private val _educations = MutableLiveData<Resource<List<Education>>>()
    val educations: LiveData<Resource<List<Education>>> = _educations

    // Properti untuk manajemen pagination
    private var currentPage = 1
    private var isLastPage = false
    private var isLoading = false
    private var currentCategorySlug: String? = null

    // Fungsi ini tetap sama, tapi sekarang akan memanggil fungsi baru
    fun getEducationsByCategory(categorySlug: String) {
        // Panggil fetchEducations dengan flag refresh = true
        fetchEducations(categorySlug, isRefresh = true)
    }

    // BARU: Fungsi untuk memuat halaman selanjutnya
    fun loadMoreEducations() {
        // Panggil fetchEducations tanpa refresh
        currentCategorySlug?.let { slug ->
            fetchEducations(slug, isRefresh = false)
        }
    }

    // DIUBAH: Logika utama dipindahkan ke sini
    private fun fetchEducations(categorySlug: String, isRefresh: Boolean) {
        // INILAH "GERBANG"-nya. Hentikan jika sedang loading atau sudah di halaman terakhir.
        if (isLoading || (isLastPage && !isRefresh)) return

        // Jika ini refresh (panggilan pertama atau swipe-to-refresh), reset state
        if (isRefresh) {
            currentPage = 1
            isLastPage = false
            currentCategorySlug = categorySlug
        }

        viewModelScope.launch {
            isLoading = true // Kunci gerbangnya
            // Tampilkan loading utama hanya saat refresh
            if (isRefresh) {
                _educations.postValue(Resource.Loading())
            }

            // Gunakan .collect() karena Repository Anda menggunakan Flow
            educationRepository.getEducationsByCategory(categorySlug, currentPage).collect { result ->
                when (result) {
                    is Resource.Success -> {
                        val response = result.data!!
                        // Cek apakah ini halaman terakhir dari meta
                        isLastPage = response.meta?.currentPage == response.meta?.lastPage

                        // Ambil daftar yang sudah ada
                        val currentList = if (isRefresh) emptyList() else (_educations.value as? Resource.Success)?.data ?: emptyList()
                        // Gabungkan daftar lama dengan yang baru
                        val newList = currentList + response.data

                        _educations.postValue(Resource.Success(newList))
                        currentPage++ // Naikkan nomor halaman untuk panggilan berikutnya
                    }
                    is Resource.Error -> {
                        _educations.postValue(Resource.Error(result.message ?: "Terjadi kesalahan"))
                    }
                    is Resource.Loading -> {
                        // Tidak perlu melakukan apa-apa di sini
                    }
                }
            }
            isLoading = false // Buka kembali gerbangnya setelah selesai
        }
    }
}