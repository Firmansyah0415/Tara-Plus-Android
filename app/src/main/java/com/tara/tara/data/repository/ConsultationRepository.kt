package com.tara.tara.data.repository

import com.tara.tara.data.model.ConsultationListResponse
import com.tara.tara.data.model.ConsultationRequest
import com.tara.tara.data.model.ConsultationResponse
import com.tara.tara.data.model.DeleteResponse
import com.tara.tara.data.model.MessageRequest
import com.tara.tara.data.model.MessageResponse
import com.tara.tara.data.remote.api.ConsultationApiService
import retrofit2.Response
import javax.inject.Inject

class ConsultationRepository @Inject constructor(
    private val apiService: ConsultationApiService
) {
    suspend fun getConsultations(page: Int = 1): Response<ConsultationListResponse> {
        return apiService.getConsultations(page)
    }

    suspend fun createConsultation(subject: String, body: String): Response<ConsultationResponse> {
        val request = ConsultationRequest(subject, body)
        return apiService.createConsultation(request)
    }

    suspend fun getConsultationDetail(id: Int): Response<ConsultationResponse> {
        return apiService.getConsultationDetail(id)
    }

    suspend fun replyToConsultation(id: Int, body: String): Response<MessageResponse> {
        val request = MessageRequest(body)
        return apiService.replyToConsultation(id, request)
    }

    suspend fun deleteConsultation(id: Int): Response<DeleteResponse> {
        return apiService.deleteConsultation(id)
    }
}