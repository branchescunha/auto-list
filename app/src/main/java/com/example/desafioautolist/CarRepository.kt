package com.example.desafioautolist

import kotlinx.coroutines.flow.Flow

class CarRepository(private val dao: CarDao) {

    val cars: Flow<List<Car>> = dao.getAllCars()

    suspend fun addCar(car: Car) {
        dao.insertCar(car)
    }

    suspend fun deleteCar(car: Car) {
        dao.deleteCar(car)
    }
}