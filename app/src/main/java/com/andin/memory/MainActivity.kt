
package com.andin.memory

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AndinMemoryApp()
        }
    }
}

@Composable
fun AndinMemoryApp() {
    var story by remember { mutableStateOf("") }
    var memories by remember { mutableStateOf(listOf<String>()) }

    val cream = Color(0xFFFFF8EF)
    val brown = Color(0xFF795548)

    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(cream)
                .padding(20.dp)
        ) {
            Text(
                text = "Andin Memory",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = brown
            )

            Text(
                text = "Simpan setiap kenangan berharga ❤️",
                color = brown,
                modifier = Modifier.padding(top = 6.dp, bottom = 24.dp)
            )

            OutlinedTextField(
                value = story,
                onValueChange = { story = it },
                label = { Text("Tuliskan kenanganmu...") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Button(
                onClick = {
                    if (story.isNotBlank()) {
                        memories = memories + story
                        story = ""
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = brown
                )
            ) {
                Text("Simpan Kenangan")
            }

            Text(
                text = "Kenangan Saya",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = brown,
                modifier = Modifier.padding(top = 28.dp, bottom = 12.dp)
            )

            LazyColumn {
                items(memories.size) { index ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = memories[index],
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
        }
    }
}
