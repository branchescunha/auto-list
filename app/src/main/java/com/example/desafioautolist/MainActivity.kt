package com.example.desafioautolist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.room.Room
import com.example.desafioautolist.ui.theme.DesafioautolistTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = Room.databaseBuilder(
            applicationContext,
            CarDatabase::class.java,
            "cars_database"
        )
            .fallbackToDestructiveMigration(false)
            .build()

        val repository = CarRepository(database.carDao())
        val viewModel = CarViewModel(repository)

        setContent {
            DesafioautolistTheme {
                CarScreen(viewModel)
            }
        }
    }
}

data class CarColorOption(
    val name: String,
    val value: String,
    val color: Color
)

@Composable
fun CarScreen(viewModel: CarViewModel) {
    val cars by viewModel.cars.collectAsState()

    val colorOptions = listOf(
        CarColorOption("Vermelho", "red", Color(0xFFE53935)),
        CarColorOption("Preto", "black", Color(0xFF212121)),
        CarColorOption("Azul", "blue", Color(0xFF1E88E5)),
        CarColorOption("Prata", "silver", Color(0xFF9E9E9E)),
        CarColorOption("Branco", "white", Color(0xFFF5F5F5))
    )

    var brand by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(colorOptions.first()) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFF6F1FF)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = 18.dp,
                    end = 18.dp,
                    bottom = 18.dp,
                    top = 54.dp
                )
        ) {
            Text(
                text = "AutoList",
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF5E35B1)
            )

            Text(
                text = "Cadastro de carros com Room",
                fontSize = 15.sp,
                color = Color(0xFF6D6475)
            )

            Spacer(modifier = Modifier.height(18.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = brand,
                        onValueChange = { brand = it },
                        label = { Text("Marca") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = model,
                        onValueChange = { model = it },
                        label = { Text("Modelo") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = year,
                            onValueChange = { year = it.filter { char -> char.isDigit() } },
                            label = { Text("Ano") },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )

                        OutlinedTextField(
                            value = price,
                            onValueChange = { price = it.filter { char -> char.isDigit() } },
                            label = { Text("Preço") },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                    }

                    Text(
                        text = "Cor do carro",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF2F2A36)
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        colorOptions.forEach { option ->
                            ColorOptionItem(
                                option = option,
                                selected = selectedColor.value == option.value,
                                onClick = { selectedColor = option }
                            )
                        }
                    }

                    Button(
                        onClick = {
                            viewModel.addCar(
                                brand = brand,
                                model = model,
                                year = year,
                                price = price,
                                color = selectedColor.value
                            )

                            if (
                                brand.isNotBlank() &&
                                model.isNotBlank() &&
                                year.isNotBlank() &&
                                price.isNotBlank()
                            ) {
                                brand = ""
                                model = ""
                                year = ""
                                price = ""
                                selectedColor = colorOptions.first()
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF5E35B1)
                        )
                    ) {
                        Text("Cadastrar carro")
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Carros cadastrados",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF24212A)
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (cars.isEmpty()) {
                EmptyListMessage()
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(cars) { car ->
                        CarItem(
                            car = car,
                            onDelete = { viewModel.deleteCar(car) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ColorOptionItem(
    option: CarColorOption,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(42.dp)
            .height(34.dp)
            .background(
                color = option.color,
                shape = RoundedCornerShape(12.dp)
            )
            .border(
                width = if (selected) 3.dp else 1.dp,
                color = if (selected) Color(0xFF5E35B1) else Color(0xFFD8D0E6),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
    )
}

@Composable
fun EmptyListMessage() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Text(
            text = "Nenhum carro cadastrado ainda.",
            modifier = Modifier.padding(18.dp),
            color = Color(0xFF6D6475),
            fontSize = 15.sp
        )
    }
}

@Composable
fun CarItem(
    car: Car,
    onDelete: () -> Unit
) {

    val carColor = when (car.color) {
        "black" -> Color(0xFF212121)
        "blue" -> Color(0xFF1E88E5)
        "silver" -> Color(0xFF9E9E9E)
        "white" -> Color(0xFFF5F5F5)
        else -> Color(0xFFE53935)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .width(92.dp)
                    .height(72.dp)
                    .background(
                        color = carColor.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = "🚗",
                    fontSize = 32.sp
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = car.brand,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF5E35B1)
                )

                Text(
                    text = car.model,
                    fontSize = 14.sp,
                    color = Color(0xFF2F2A36)
                )

                Text(
                    text = "Ano: ${car.year}",
                    fontSize = 13.sp,
                    color = Color(0xFF6D6475)
                )

                Text(
                    text = "R$ ${car.price}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF2F2A36)
                )

                TextButton(
                    onClick = onDelete
                ) {
                    Text(
                        text = "Remover",
                        color = Color(0xFFD32F2F)
                    )
                }
            }
        }
    }
}