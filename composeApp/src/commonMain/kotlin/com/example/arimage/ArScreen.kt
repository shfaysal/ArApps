package com.example.arimage

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ArScreen(modifier: Modifier = Modifier) {
    val animals = remember {
        listOf(
            Animal("fox", "Fox", "fox"),
            Animal("dog", "Dog", "dog")
        )
    }

    var selected by remember { mutableStateOf(animals.first()) }
    var resetSignal by remember { mutableStateOf(0) }
    var removeSignal by remember { mutableStateOf(0) }
    var takePhotoSignal by remember { mutableStateOf(0) }

    Box(modifier.fillMaxSize()) {
        ArSurface(
            modifier = Modifier.fillMaxSize(),
            selectedAssetKey = selected.assetKey,
            resetSignal = resetSignal,
            removeLastSignal = removeSignal,
            takePhotoSignal = takePhotoSignal
        )

        // Overlay UI
        Column(
            Modifier.fillMaxSize().padding(12.dp),
            verticalArrangement = Arrangement.Bottom
        ) {
            Card {
                Column(Modifier.padding(12.dp)) {
                    Text("Tap to place: ${selected.name}")
                    Spacer(Modifier.height(8.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(animals) { a ->
                            FilterChip(
                                selected = a.id == selected.id,
                                onClick = { selected = a },
                                label = { Text(a.name) }
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { resetSignal++ }) { Text("Reset") }
                        OutlinedButton(onClick = { removeSignal++ }) { Text("Remove last") }
                        Button(onClick = { takePhotoSignal++ }) { Text("Take photo") }
                    }
                }
            }
        }
    }
}