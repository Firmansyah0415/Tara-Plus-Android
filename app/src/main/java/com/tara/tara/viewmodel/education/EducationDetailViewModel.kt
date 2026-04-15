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
class EducationDetailViewModel @Inject constructor(
    private val educationRepository: EducationRepository
) : ViewModel() {

    private val _educationDetail = MutableLiveData<Resource<Education>>()
    val educationDetail: LiveData<Resource<Education>> = _educationDetail

    fun getEducationDetail(slug: String) {
        viewModelScope.launch {
            educationRepository.getEducationDetail(slug).collect { result ->
                _educationDetail.value = result
            }
        }
    }
}