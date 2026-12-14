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
import org.mockito.Mockito.never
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
    fun `test método saveAppointment cuando lanza excepción`() = runBlocking {
        // given
        val appointment = Appointment(
            petName = "Tommy",
            breed = "pitbull",
            ownerName = "Pedro",
            phone = "3022222222",
            symptom = "No come",
            imageUrl = ""
        )
        `when`(appointmentRepository.getDogImageByBreed("pitbull"))
            .thenThrow(RuntimeException("Network error"))

        // when
        viewModel.saveAppointment(appointment)

        // then
        verify(appointmentRepository).getDogImageByBreed("pitbull")
        verify(appointmentRepository, never()).saveAppointment(appointment)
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
    fun `test método getBreeds cuando lanza excepción`() = runBlocking {
        // given
        `when`(appointmentRepository.getBreeds()).thenThrow(RuntimeException("API error"))

        // when
        viewModel.getBreeds()

        // then
        verify(appointmentRepository).getBreeds()
        assertNull(viewModel.listBreeds.value)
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

    @Test
    fun `test método getListAppointment con lista vacía`() = runBlocking {
        // given
        val emptyList = mutableListOf<Appointment>()
        `when`(appointmentRepository.getListAppointment()).thenReturn(emptyList)

        // when
        viewModel.getListAppointment()

        // then
        verify(appointmentRepository).getListAppointment()
        assertEquals(emptyList, viewModel.listAppointment.value)
        assertNull(viewModel.listAppointmentError.value)
        assertFalse(viewModel.progresState.value ?: true)
    }

    @Test
    fun `test método getListAppointment fallido`() = runBlocking {
        // given
        `when`(appointmentRepository.getListAppointment()).thenThrow(RuntimeException("Firestore error"))

        // when
        viewModel.getListAppointment()

        // then
        verify(appointmentRepository).getListAppointment()
        assertEquals(true, viewModel.listAppointmentError.value)
        assertFalse(viewModel.progresState.value ?: true)
    }

    @Test
    fun `test método clearListAppointmentError`() = runBlocking {
        // given
        `when`(appointmentRepository.getListAppointment()).thenThrow(RuntimeException("Firestore error"))
        viewModel.getListAppointment()
        assertTrue(viewModel.listAppointmentError.value == true)

        // when
        viewModel.clearListAppointmentError()

        // then
        assertNull(viewModel.listAppointmentError.value)
    }

    @Test
    fun `test método getAppointmentById`() = runBlocking {
        // given
        val appointment = Appointment(
            id = 1,
            petName = "Cory",
            breed = "pitbull",
            ownerName = "Walter",
            phone = "3045675518",
            symptom = "Tiene garrapatas",
            imageUrl = "https://images.dog.ceo/pitbull.jpg"
        )
        `when`(appointmentRepository.getAppointmentById(1)).thenReturn(appointment)

        // when
        viewModel.getAppointmentById(1)

        // then
        verify(appointmentRepository).getAppointmentById(1)
        assertEquals(appointment, viewModel.appointmentDetail.value)
        assertFalse(viewModel.progresState.value ?: true)
    }

    @Test
    fun `test método getAppointmentById cuando no existe`() = runBlocking {
        // given
        `when`(appointmentRepository.getAppointmentById(99)).thenReturn(null)

        // when
        viewModel.getAppointmentById(99)

        // then
        verify(appointmentRepository).getAppointmentById(99)
        assertNull(viewModel.appointmentDetail.value)
        assertFalse(viewModel.progresState.value ?: true)
    }

    @Test
    fun `test método getAppointmentById cuando lanza excepción`() = runBlocking {
        // given
        `when`(appointmentRepository.getAppointmentById(1))
            .thenThrow(RuntimeException("Firestore error"))

        // when
        viewModel.getAppointmentById(1)

        // then
        verify(appointmentRepository).getAppointmentById(1)
        assertNull(viewModel.appointmentDetail.value)
        assertFalse(viewModel.progresState.value ?: true)
    }

    @Test
    fun `test método deleteAppointment exitoso`() = runBlocking {
        // given
        val appointment = Appointment(
            id = 1,
            petName = "Cory",
            breed = "pitbull",
            ownerName = "Walter",
            phone = "3045675518",
            symptom = "Tiene garrapatas",
            imageUrl = "https://images.dog.ceo/pitbull.jpg"
        )
        `when`(appointmentRepository.deleteAppointment(appointment)).thenReturn(true)

        // when
        viewModel.deleteAppointment(appointment)

        // then
        verify(appointmentRepository).deleteAppointment(appointment)
        assertEquals(true, viewModel.deleteAppointmentState.value)
        assertFalse(viewModel.progresState.value ?: true)
    }

    @Test
    fun `test método deleteAppointment fallido`() = runBlocking {
        // given
        val appointment = Appointment(
            id = 1,
            petName = "Cory",
            breed = "pitbull",
            ownerName = "Walter",
            phone = "3045675518",
            symptom = "Tiene garrapatas",
            imageUrl = "https://images.dog.ceo/pitbull.jpg"
        )
        `when`(appointmentRepository.deleteAppointment(appointment)).thenReturn(false)

        // when
        viewModel.deleteAppointment(appointment)

        // then
        assertEquals(false, viewModel.deleteAppointmentState.value)
        assertFalse(viewModel.progresState.value ?: true)
    }

    @Test
    fun `test método deleteAppointment cuando lanza excepción`() = runBlocking {
        // given
        val appointment = Appointment(
            id = 1,
            petName = "Cory",
            breed = "pitbull",
            ownerName = "Walter",
            phone = "3045675518",
            symptom = "Tiene garrapatas",
            imageUrl = "https://images.dog.ceo/pitbull.jpg"
        )
        `when`(appointmentRepository.deleteAppointment(appointment))
            .thenThrow(RuntimeException("Firestore error"))

        // when
        viewModel.deleteAppointment(appointment)

        // then
        verify(appointmentRepository).deleteAppointment(appointment)
        assertEquals(false, viewModel.deleteAppointmentState.value)
        assertFalse(viewModel.progresState.value ?: true)
    }

    @Test
    fun `test método clearDeleteAppointmentState`() = runBlocking {
        // given
        val appointment = Appointment(
            id = 1,
            petName = "Cory",
            breed = "pitbull",
            ownerName = "Walter",
            phone = "3045675518",
            symptom = "Tiene garrapatas",
            imageUrl = "https://images.dog.ceo/pitbull.jpg"
        )
        `when`(appointmentRepository.deleteAppointment(appointment)).thenReturn(true)
        viewModel.deleteAppointment(appointment)
        assertTrue(viewModel.deleteAppointmentState.value == true)

        // when
        viewModel.clearDeleteAppointmentState()

        // then
        assertNull(viewModel.deleteAppointmentState.value)
    }

    @Test
    fun `test método updateAppointment cambiando raza actualiza imagen`() = runBlocking {
        // given
        val appointment = Appointment(
            id = 1,
            petName = "Cory",
            breed = "akita",
            ownerName = "Walter",
            phone = "3045675518",
            symptom = "Tiene garrapatas",
            imageUrl = "https://images.dog.ceo/old.jpg"
        )
        val newImageUrl = "https://images.dog.ceo/akita.jpg"
        val updatedAppointment = appointment.copy(imageUrl = newImageUrl)
        `when`(appointmentRepository.getDogImageByBreed("akita")).thenReturn(newImageUrl)
        `when`(appointmentRepository.updateAppointment(updatedAppointment)).thenReturn(true)

        // when
        viewModel.updateAppointment(appointment, breedChanged = true)

        // then
        verify(appointmentRepository).getDogImageByBreed("akita")
        verify(appointmentRepository).updateAppointment(updatedAppointment)
        assertEquals(true, viewModel.updateAppointmentState.value)
        assertFalse(viewModel.progresState.value ?: true)
    }

    @Test
    fun `test método updateAppointment sin cambiar raza conserva imagen`() = runBlocking {
        // given
        val appointment = Appointment(
            id = 1,
            petName = "Cory Editado",
            breed = "pitbull",
            ownerName = "Walter",
            phone = "3045675518",
            symptom = "Tiene garrapatas",
            imageUrl = "https://images.dog.ceo/pitbull.jpg"
        )
        `when`(appointmentRepository.updateAppointment(appointment)).thenReturn(true)

        // when
        viewModel.updateAppointment(appointment, breedChanged = false)

        // then
        verify(appointmentRepository, never()).getDogImageByBreed("pitbull")
        verify(appointmentRepository).updateAppointment(appointment)
        assertEquals(true, viewModel.updateAppointmentState.value)
        assertFalse(viewModel.progresState.value ?: true)
    }

    @Test
    fun `test método updateAppointment fallido`() = runBlocking {
        // given
        val appointment = Appointment(
            id = 1,
            petName = "Cory",
            breed = "pitbull",
            ownerName = "Walter",
            phone = "3045675518",
            symptom = "Tiene garrapatas",
            imageUrl = "https://images.dog.ceo/pitbull.jpg"
        )
        `when`(appointmentRepository.updateAppointment(appointment)).thenReturn(false)

        // when
        viewModel.updateAppointment(appointment, breedChanged = false)

        // then
        assertEquals(false, viewModel.updateAppointmentState.value)
        assertFalse(viewModel.progresState.value ?: true)
    }

    @Test
    fun `test método updateAppointment con imagen vacía consulta nueva imagen`() = runBlocking {
        // given
        val appointment = Appointment(
            id = 1,
            petName = "Cory",
            breed = "beagle",
            ownerName = "Walter",
            phone = "3045675518",
            symptom = "No come",
            imageUrl = ""
        )
        val newImageUrl = "https://images.dog.ceo/beagle.jpg"
        val updatedAppointment = appointment.copy(imageUrl = newImageUrl)
        `when`(appointmentRepository.getDogImageByBreed("beagle")).thenReturn(newImageUrl)
        `when`(appointmentRepository.updateAppointment(updatedAppointment)).thenReturn(true)

        // when
        viewModel.updateAppointment(appointment, breedChanged = false)

        // then
        verify(appointmentRepository).getDogImageByBreed("beagle")
        verify(appointmentRepository).updateAppointment(updatedAppointment)
        assertEquals(true, viewModel.updateAppointmentState.value)
        assertFalse(viewModel.progresState.value ?: true)
    }

    @Test
    fun `test método updateAppointment cambiando raza con imagen vacía conserva imagen anterior`() = runBlocking {
        // given
        val appointment = Appointment(
            id = 1,
            petName = "Cory",
            breed = "akita",
            ownerName = "Walter",
            phone = "3045675518",
            symptom = "No come",
            imageUrl = "https://images.dog.ceo/old.jpg"
        )
        `when`(appointmentRepository.getDogImageByBreed("akita")).thenReturn("")
        `when`(appointmentRepository.updateAppointment(appointment)).thenReturn(true)

        // when
        viewModel.updateAppointment(appointment, breedChanged = true)

        // then
        verify(appointmentRepository).getDogImageByBreed("akita")
        verify(appointmentRepository).updateAppointment(appointment)
        assertEquals(true, viewModel.updateAppointmentState.value)
        assertFalse(viewModel.progresState.value ?: true)
    }

    @Test
    fun `test método updateAppointment cuando lanza excepción`() = runBlocking {
        // given
        val appointment = Appointment(
            id = 1,
            petName = "Cory",
            breed = "pitbull",
            ownerName = "Walter",
            phone = "3045675518",
            symptom = "Tiene garrapatas",
            imageUrl = "https://images.dog.ceo/pitbull.jpg"
        )
        `when`(appointmentRepository.updateAppointment(appointment))
            .thenThrow(RuntimeException("Firestore error"))

        // when
        viewModel.updateAppointment(appointment, breedChanged = false)

        // then
        verify(appointmentRepository).updateAppointment(appointment)
        assertEquals(false, viewModel.updateAppointmentState.value)
        assertFalse(viewModel.progresState.value ?: true)
    }

    @Test
    fun `test método clearUpdateAppointmentState`() = runBlocking {
        // given
        val appointment = Appointment(
            id = 1,
            petName = "Cory",
            breed = "pitbull",
            ownerName = "Walter",
            phone = "3045675518",
            symptom = "Tiene garrapatas",
            imageUrl = "https://images.dog.ceo/pitbull.jpg"
        )
        `when`(appointmentRepository.updateAppointment(appointment)).thenReturn(true)
        viewModel.updateAppointment(appointment, breedChanged = false)
        assertTrue(viewModel.updateAppointmentState.value == true)

        // when
        viewModel.clearUpdateAppointmentState()

        // then
        assertNull(viewModel.updateAppointmentState.value)
    }
}
