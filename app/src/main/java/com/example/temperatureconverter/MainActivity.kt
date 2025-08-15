package com.example.temperatureconverter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.temperatureconverter.ui.theme.TemperatureConverterTheme
import java.math.RoundingMode
import java.text.DecimalFormat

enum class TemperatureUnit { FAHRENHEIT, CELSIUS }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Force light theme by setting darkTheme=false
            TemperatureConverterTheme(darkTheme = false) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MyApp()
                }
            }
        }
    }
}

class TemperatureViewModel : ViewModel() {
    var currentUnit by mutableStateOf(TemperatureUnit.FAHRENHEIT)
        private set
    var convTemp by mutableStateOf("")
        private set

    fun toggleUnit() {
        currentUnit = if (currentUnit == TemperatureUnit.FAHRENHEIT)
            TemperatureUnit.CELSIUS else TemperatureUnit.FAHRENHEIT
        convTemp = ""
    }

    fun calculate(temperature: String) {
        if (temperature.isBlank()) {
            convTemp = ""
            return
        }
        val tempValue = temperature.toDoubleOrNull()
        if (tempValue == null) {
            convTemp = "Invalid Input"
            return
        }

        val result = if (currentUnit == TemperatureUnit.FAHRENHEIT) {
            (tempValue - 32) * 5 / 9  // F to C
        } else {
            (tempValue * 9 / 5) + 32  // C to F
        }

        val df = DecimalFormat("#.##").apply { roundingMode = RoundingMode.HALF_UP }
        convTemp = df.format(result) +
                if (currentUnit == TemperatureUnit.FAHRENHEIT) "\u2103" else "\u2109"
    }
}

@Composable
fun MyApp(viewModel: TemperatureViewModel = viewModel()) {
    var inputState by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    MainScreen(
        currentUnit = viewModel.currentUnit,
        result = viewModel.convTemp,
        inputState = inputState,
        isError = isError,
        onInputChange = {
            inputState = it
            isError = it.isNotBlank() && it.toDoubleOrNull() == null
            if (!isError) viewModel.calculate(it)
        },
        toggleUnit = {
            viewModel.toggleUnit()
            inputState = ""
            isError = false
        }
    )
}

@Composable
fun MainScreen(
    currentUnit: TemperatureUnit,
    result: String,
    inputState: String,
    isError: Boolean,
    onInputChange: (String) -> Unit,
    toggleUnit: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .padding(16.dp)
            .fillMaxSize()
    ) {
        Text(
            text = "Temperature Converter",
            modifier = Modifier.padding(bottom = 16.dp, top = 40.dp),
            style = MaterialTheme.typography.headlineMedium
        )

        Card(
            elevation = CardDefaults.cardElevation(defaultElevation = 9.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(16.dp)
            ) {
                Switch(
                    checked = currentUnit == TemperatureUnit.FAHRENHEIT,
                    onCheckedChange = { toggleUnit() }
                )
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(
                    value = inputState,
                    onValueChange = onInputChange,
                    isError = isError,
                    label = { Text("Enter temperature") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    trailingIcon = {
                        Text(
                            text = if (currentUnit == TemperatureUnit.FAHRENHEIT) "\u2109" else "\u2103",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                )
            }
        }

        if (isError) {
            Text(
                text = "Invalid number",
                color = Color.Red,
                modifier = Modifier.padding(top = 8.dp),
                fontSize = MaterialTheme.typography.bodyLarge.fontSize
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        AnimatedVisibility(
            visible = result.isNotBlank() && !isError,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Text(
                text = "Result: $result",
                style = MaterialTheme.typography.headlineMedium
            )
        }
    }
}

//@Preview(showBackground = true)
//@Composable
//fun FahrenheitPreview() {
//    TemperatureConverterTheme(darkTheme = false) {
//        MainScreen(
//            currentUnit = TemperatureUnit.FAHRENHEIT,
//            result = "37°C",
//            inputState = "98.6",
//            isError = false,
//            onInputChange = {},
//            toggleUnit = {}
//        )
//    }
//}
@Preview(showBackground = true)
@Composable
fun InvalidInputPreview() {
    TemperatureConverterTheme(darkTheme = false) {
        MainScreen(
            currentUnit = TemperatureUnit.FAHRENHEIT,
            result = "Invalid Input",
            inputState = "abc123",
            isError = true,
            onInputChange = {},
            toggleUnit = {}
        )
    }
}

