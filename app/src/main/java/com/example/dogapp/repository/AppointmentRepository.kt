package com.example.dogapp.repository

import com.example.dogapp.data.AppointmentDao
import com.example.dogapp.model.Appointment
import com.example.dogapp.webservice.ApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class AppointmentRepository @Inject constructor(
    private val appointmentDao: AppointmentDao,
    private val apiService: ApiService
) {

    suspend fun saveAppointment(appointment: Appointment) {
        withContext(Dispatchers.IO) {
            appointmentDao.saveAppointment(appointment)
        }
    }

    suspend fun getListAppointment(): MutableList<Appointment> {
        return withContext(Dispatchers.IO) {
            appointmentDao.getListAppointment()
        }
    }

    suspend fun deleteAppointment(appointment: Appointment) {
        withContext(Dispatchers.IO) {
            appointmentDao.deleteAppointment(appointment)
        }
    }

    suspend fun updateAppointment(appointment: Appointment) {
        withContext(Dispatchers.IO) {
            appointmentDao.updateAppointment(appointment)
        }
    }

    suspend fun getBreeds(): MutableList<String> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getBreeds()
                response.message.keys.toMutableList()
            } catch (e: Exception) {
                e.printStackTrace()
                mutableListOf()
            }
        }
    }

    suspend fun getDogImageByBreed(breed: String): String {
        return withContext(Dispatchers.IO) {
            try {
                apiService.getBreedImage(breed.trim().lowercase()).message
            } catch (e: Exception) {
                e.printStackTrace()
                ""
            }
        }
    }
}
