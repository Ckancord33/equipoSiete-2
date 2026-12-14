package com.example.dogapp.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dogapp.model.Appointment
import com.example.dogapp.repository.AppointmentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppointmentViewModel @Inject constructor(
    private val appointmentRepository: AppointmentRepository
) : ViewModel() {

    private val _listAppointment = MutableLiveData<MutableList<Appointment>>()
    val listAppointment: LiveData<MutableList<Appointment>> get() = _listAppointment

    private val _listAppointmentError = MutableLiveData<Boolean?>()
    val listAppointmentError: LiveData<Boolean?> get() = _listAppointmentError

    private val _listBreeds = MutableLiveData<MutableList<String>>()
    val listBreeds: LiveData<MutableList<String>> get() = _listBreeds

    private val _progresState = MutableLiveData(false)
    val progresState: LiveData<Boolean> = _progresState

    private val _saveAppointmentState = MutableLiveData<Boolean?>()
    val saveAppointmentState: LiveData<Boolean?> get() = _saveAppointmentState

    private val _appointmentDetail = MutableLiveData<Appointment?>()
    val appointmentDetail: LiveData<Appointment?> get() = _appointmentDetail

    private val _deleteAppointmentState = MutableLiveData<Boolean?>()
    val deleteAppointmentState: LiveData<Boolean?> get() = _deleteAppointmentState

    private val _updateAppointmentState = MutableLiveData<Boolean?>()
    val updateAppointmentState: LiveData<Boolean?> get() = _updateAppointmentState

    fun saveAppointment(appointment: Appointment) {
        viewModelScope.launch {
            _progresState.value = true
            try {
                val imageUrl = appointmentRepository.getDogImageByBreed(appointment.breed)
                val appointmentWithImage = appointment.copy(imageUrl = imageUrl)
                val saved = appointmentRepository.saveAppointment(appointmentWithImage)
                _progresState.value = false
                _saveAppointmentState.value = saved
            } catch (e: Exception) {
                Log.e("AppointmentViewModel", "Error al guardar la cita", e)
                _progresState.value = false
                _saveAppointmentState.value = false
            }
        }
    }

    fun clearSaveAppointmentState() {
        _saveAppointmentState.value = null
    }

    fun getListAppointment() {
        viewModelScope.launch {
            _progresState.value = true
            try {
                _listAppointment.value = appointmentRepository.getListAppointment()
                _progresState.value = false
            } catch (e: Exception) {
                Log.e("AppointmentViewModel", "Error al obtener la lista de citas", e)
                _progresState.value = false
                _listAppointmentError.value = true
            }
        }
    }

    fun clearListAppointmentError() {
        _listAppointmentError.value = null
    }

    fun getBreeds() {
        viewModelScope.launch {
            _progresState.value = true
            try {
                _listBreeds.value = appointmentRepository.getBreeds()
                _progresState.value = false
            } catch (e: Exception) {
                Log.e("AppointmentViewModel", "Error al obtener las razas", e)
                _progresState.value = false
            }
        }
    }

    fun getAppointmentById(id: Int) {
        viewModelScope.launch {
            _progresState.value = true
            try {
                _appointmentDetail.value = appointmentRepository.getAppointmentById(id)
                _progresState.value = false
            } catch (e: Exception) {
                Log.e("AppointmentViewModel", "Error al obtener el detalle de la cita", e)
                _progresState.value = false
            }
        }
    }

    fun deleteAppointment(appointment: Appointment) {
        viewModelScope.launch {
            _progresState.value = true
            try {
                val deleted = appointmentRepository.deleteAppointment(appointment)
                _progresState.value = false
                _deleteAppointmentState.value = deleted
            } catch (e: Exception) {
                Log.e("AppointmentViewModel", "Error al eliminar la cita", e)
                _progresState.value = false
                _deleteAppointmentState.value = false
            }
        }
    }

    fun clearDeleteAppointmentState() {
        _deleteAppointmentState.value = null
    }

    fun updateAppointment(appointment: Appointment, breedChanged: Boolean = false) {
        viewModelScope.launch {
            _progresState.value = true
            try {
                val imageUrl = if (breedChanged || appointment.imageUrl.isEmpty()) {
                    val newUrl = appointmentRepository.getDogImageByBreed(appointment.breed)
                    if (newUrl.isNotEmpty()) newUrl else appointment.imageUrl
                } else {
                    appointment.imageUrl
                }
                val updatedAppointment = appointment.copy(imageUrl = imageUrl)
                val updated = appointmentRepository.updateAppointment(updatedAppointment)
                _progresState.value = false
                _updateAppointmentState.value = updated
            } catch (e: Exception) {
                Log.e("AppointmentViewModel", "Error al actualizar la cita", e)
                _progresState.value = false
                _updateAppointmentState.value = false
            }
        }
    }

    fun clearUpdateAppointmentState() {
        _updateAppointmentState.value = null
    }
}
