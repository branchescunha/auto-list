package com.example.desafioautolist

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [Car::class],
    version = 2
)
abstract class CarDatabase : RoomDatabase() {

    abstract fun carDao(): CarDao
}