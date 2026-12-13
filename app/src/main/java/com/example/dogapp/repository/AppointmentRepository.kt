package com.example.dogapp.repository

import android.util.Log
import com.example.dogapp.data.AppointmentDao
import com.example.dogapp.model.Appointment
import com.example.dogapp.utils.Constants.COLLECTION_APPOINTMENTS
import com.example.dogapp.webservice.ApiService
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

class AppointmentRepository @Inject constructor(
    private val appointmentDao: AppointmentDao,
    private val firestore: FirebaseFirestore,
    private val apiService: ApiService
) {

    suspend fun saveAppointment(appointment: Appointment): Boolean {
        return suspendCoroutine { continuation ->
            firestore.collection(COLLECTION_APPOINTMENTS)
                .orderBy("id", Query.Direction.DESCENDING)
                .limit(1)
                .get()
                .addOnSuccessListener { snapshot ->
                    val nextId = (snapshot.documents.firstOrNull()?.getLong("id")?.toInt() ?: 0) + 1
                    val appointmentWithId = appointment.copy(id = nextId)
                    firestore.collection(COLLECTION_APPOINTMENTS)
                        .document(nextId.toString())
                        .set(appointmentWithId)
                        .addOnSuccessListener {
                            continuation.resume(true)
                        }
                        .addOnFailureListener { e ->
                            Log.e("AppointmentRepository", "Error al guardar la cita en Firestore", e)
                            continuation.resume(false)
                        }
                }
                .addOnFailureListener { e ->
                    Log.e("AppointmentRepository", "Error al consultar el último turno en Firestore", e)
                    continuation.resume(false)
                }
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
                Log.e("AppointmentRepository", "Error al obtener las razas", e)
                mutableListOf()
            }
        }
    }

    suspend fun getDogImageByBreed(breed: String): String {
        return withContext(Dispatchers.IO) {
            try {
                apiService.getBreedImage(breed.trim().lowercase()).message
            } catch (e: Exception) {
                Log.e("AppointmentRepository", "Error al obtener la imagen de la raza", e)
                ""
            }
        }
    }
}
