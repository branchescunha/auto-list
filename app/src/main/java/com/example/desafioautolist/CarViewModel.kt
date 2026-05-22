package com.example.desafioautolist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CarViewModel(
    private val repository: CarRepository
) : ViewModel() {

    val cars: StateFlow<List<Car>> = repository.cars.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun addCar(
        brand: String,
        model: String,
        year: String,
        price: String,
        color: String
    ) {
        if (
            brand.isBlank() ||
            model.isBlank() ||
            year.isBlank() ||
            price.isBlank()
        ) {
            return
        }

        viewModelScope.launch {
            repository.addCar(
                Car(
                    brand = brand,
                    model = model,
                    year = year,
                    price = price,
                    color = color
                )
            )
        }
    }

    fun deleteCar(car: Car) {
        viewModelScope.launch {
            repository.deleteCar(car)
        }
    }
}