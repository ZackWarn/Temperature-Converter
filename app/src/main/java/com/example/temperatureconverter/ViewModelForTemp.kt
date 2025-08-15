package com.example.temperatureconverter

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class ViewModelForTem : ViewModel() {

    var isfarenheit by mutableStateOf(true)


    var convTemp by mutableStateOf("")

    fun  doSwitchToggle(){
        isfarenheit = !isfarenheit

    }


    fun calculateConv(inputValue: String){

            try{

                val temperature=inputValue.toDouble()
                if (isfarenheit) {
                    convTemp = "%.2f".format((temperature - 32) * 5 / 9)
                    convTemp+="\u2103"
                } else {
                    convTemp = "%.2f".format((temperature - 32) * 5 + 32)
                    convTemp+="\u2109"
                }
            }
            catch (e:Exception){

                convTemp="Invalid Input"
            }
        }
    }
