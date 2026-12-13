package com.example.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.dogapp.model.Appointment
import com.example.dogapp.repository.AppointmentRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations

@OptIn(ExperimentalCoroutinesApi::class)
class AppointmentViewModelTest {

    @get:Rule
    val rule = InstantTaskExecutorRule()

    private lateinit var viewModel: AppointmentViewModel

    @Mock
    private lateinit var appointmentRepository: AppointmentRepository

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = AppointmentViewModel(appointmentRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `test método saveAppointment exitoso`() = runBlocking {
        // given
        val appointment = Appointment(
            petName = "Tommy",
            breed = "pitbull",
            ownerName = "Pedro",
            phone = "3022222222",
            symptom = "No come",
            imageUrl = ""
        )
        val imageUrl = "https://images.dog.ceo/breeds/pitbull/dog.jpg"
        val appointmentWithImage = appointment.copy(imageUrl = imageUrl)
        `when`(appointmentRepository.getDogImageByBreed("pitbull")).thenReturn(imageUrl)
        `when`(appointmentRepository.saveAppointment(appointmentWithImage)).thenReturn(true)

        // when
        viewModel.saveAppointment(appointment)

        // then
        verify(appointmentRepository).getDogImageByBreed("pitbull")
        verify(appointmentRepository).saveAppointment(appointmentWithImage)
        assertEquals(true, viewModel.saveAppointmentState.value)
        assertFalse(viewModel.progresState.value ?: true)
    }

    @Test
    fun `test método saveAppointment fallido`() = runBlocking {
        // given
        val appointment = Appointment(
            petName = "Tommy",
            breed = "pitbull",
            ownerName = "Pedro",
            phone = "3022222222",
            symptom = "No come",
            imageUrl = ""
        )
        val appointmentWithImage = appointment.copy(imageUrl = "")
        `when`(appointmentRepository.getDogImageByBreed("pitbull")).thenReturn("")
        `when`(appointmentRepository.saveAppointment(appointmentWithImage)).thenReturn(false)

        // when
        viewModel.saveAppointment(appointment)

        // then
        assertEquals(false, viewModel.saveAppointmentState.value)
        assertFalse(viewModel.progresState.value ?: true)
    }

    @Test
    fun `test método clearSaveAppointmentState`() = runBlocking {
        // given
        val appointment = Appointment(
            petName = "Cory",
            breed = "akita",
            ownerName = "Walter",
            phone = "3045675518",
            symptom = "Solo duerme",
            imageUrl = ""
        )
        val appointmentWithImage = appointment.copy(imageUrl = "https://images.dog.ceo/akita.jpg")
        `when`(appointmentRepository.getDogImageByBreed("akita")).thenReturn("https://images.dog.ceo/akita.jpg")
        `when`(appointmentRepository.saveAppointment(appointmentWithImage)).thenReturn(true)
        viewModel.saveAppointment(appointment)
        assertTrue(viewModel.saveAppointmentState.value == true)

        // when
        viewModel.clearSaveAppointmentState()

        // then
        assertNull(viewModel.saveAppointmentState.value)
    }

    @Test
    fun `test método getBreeds`() = runBlocking {
        // given
        val breeds = mutableListOf("akita", "beagle", "pitbull")
        `when`(appointmentRepository.getBreeds()).thenReturn(breeds)

        // when
        viewModel.getBreeds()

        // then
        verify(appointmentRepository).getBreeds()
        assertEquals(breeds, viewModel.listBreeds.value)
        assertFalse(viewModel.progresState.value ?: true)
    }

    @Test
    fun `test método getListAppointment`() = runBlocking {
        // given
        val appointments = mutableListOf(
            Appointment(
                id = 1,
                petName = "Cory",
                breed = "pitbull",
                ownerName = "Walter",
                phone = "3045675518",
                symptom = "Fractura extremidad",
                imageUrl = "https://images.dog.ceo/pitbull.jpg"
            )
        )
        `when`(appointmentRepository.getListAppointment()).thenReturn(appointments)

        // when
        viewModel.getListAppointment()

        // then
        verify(appointmentRepository).getListAppointment()
        assertEquals(appointments, viewModel.listAppointment.value)
        assertFalse(viewModel.progresState.value ?: true)
    }
}
