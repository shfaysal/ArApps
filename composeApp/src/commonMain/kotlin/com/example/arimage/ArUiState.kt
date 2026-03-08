package com.example.arimage

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

@Stable
class ArUiState {
    val animals = listOf(
        Animal("fox", "Fox", "fox"),
        Animal("cat", "Cat", "cat"),
        Animal("chicken", "Chicken", "chicken"),
        Animal("frog", "Frog", "frog")
    )

    var selected by mutableStateOf(animals.first())
}

