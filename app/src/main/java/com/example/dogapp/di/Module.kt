package com.example.dogapp.di

import android.content.Context
import androidx.room.Room
import com.example.dogapp.data.AppointmentDB
import com.example.dogapp.data.AppointmentDao
import com.example.dogapp.utils.Constants.BASE_URL
import com.example.dogapp.utils.Constants.NAME_BD
import com.example.dogapp.webservice.ApiService
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object Module {

    @Singleton
    @Provides
    fun provideRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Singleton
    @Provides
    fun provideApiService(retrofit: Retrofit): ApiService {
        return retrofit.create(ApiService::class.java)
    }

    @Singleton
    @Provides
    fun provideFirebaseAuth(): FirebaseAuth {
        return FirebaseAuth.getInstance()
    }

    @Singleton
    @Provides
    fun provideFirestore(): FirebaseFirestore {
        return FirebaseFirestore.getInstance()
    }

    // Temporal: se elimina al migrar las citas de Room a Firestore.
    @Singleton
    @Provides
    fun provideAppointmentDB(@ApplicationContext context: Context): AppointmentDB {
        return Room.databaseBuilder(
            context,
            AppointmentDB::class.java,
            NAME_BD
        ).build()
    }

    // Temporal: se elimina al migrar las citas de Room a Firestore.
    @Singleton
    @Provides
    fun provideAppointmentDao(appointmentDB: AppointmentDB): AppointmentDao {
        return appointmentDB.appointmentDao()
    }
}
