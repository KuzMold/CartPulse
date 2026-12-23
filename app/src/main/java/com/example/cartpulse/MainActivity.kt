package com.example.cartpulse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.text.style.TextDecoration
import java.util.UUID

data class ShoppingItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val isBought: Boolean = false
)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme{
                Surface(modifier = Modifier.fillMaxSize(), color = Color(0xffe1d451)) {
                    CartPulseScreen()
                }
            }
        }
    }
}

@Composable
fun CartPulseScreen() {
    var inputText by remember { mutableStateOf("") }
    val items = remember { mutableStateListOf<ShoppingItem>() }

    val unpurchasedCount = items.count { !it.isBought }

    fun toogleBought(id: String) {
        val index = items.indexOfFirst { it.id == id }
        if (index != -1){
            val current = items[index]
            items[index]= current.copy(isBought =  !current.isBought)
        }

    }

    Column(

        modifier = Modifier
            .systemBarsPadding()
            .fillMaxSize()

            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedTextField(
            value = inputText,
            onValueChange = {inputText = it},
            singleLine = true,
            label = {Text("Что купить")},
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                val cleanText = inputText.trim()
                if (cleanText.isNotEmpty()){
                    items.add(0, ShoppingItem(title = cleanText))
                    inputText = ""
                }
            }
        ) {
            Text("Добавить")
        }

        Text("Осталось купить: $unpurchasedCount из ${items.size}")

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(
                items = items,
                key = {it.id}
            ) { item ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = item.isBought,
                            onCheckedChange = {toogleBought(item.id)}
                        )
                        Text(
                            text = item.title,
                            modifier = Modifier.weight(1f),
                            textDecoration = if (item.isBought) {
                                TextDecoration.LineThrough
                            } else {
                                TextDecoration.None
                            }
                        )
                        IconButton(onClick = { items.removeAll { it.id == item.id } }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Удалить",
                                tint = Color(0xff000000)
                            )
                        }
                    }
                }
            }
        }
    }
}