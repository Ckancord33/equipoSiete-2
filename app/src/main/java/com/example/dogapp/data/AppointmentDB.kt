package com.example.dogapp.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.dogapp.model.Appointment

@Database(entities = [Appointment::class], version = 1)
abstract class AppointmentDB : RoomDatabase() {

    abstract fun appointmentDao(): AppointmentDao
}
