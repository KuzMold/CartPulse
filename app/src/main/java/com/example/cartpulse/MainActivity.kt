package com.example.cartpulse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import java.util.UUID

data class ShoppingItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val isBought: Boolean = false
)

enum class ShopingFilter(val label: String){
    All("Все"),
    Active("Купить"),
    Done("Куплено")

}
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

    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf(ShopingFilter.All) }

    val visibleItems by remember {
        derivedStateOf {
            items.filter { item ->
                val matchesFilter = when (activeFilter) {
                    ShopingFilter.All -> true
                    ShopingFilter.Active -> !item.isBought
                    ShopingFilter.Done -> item.isBought
                }
                val matchesSearch = item.title.contains(searchQuery.trim(), ignoreCase = true)
                matchesFilter && matchesSearch
            }
        }
    }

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
        IconButton(onClick = { items.removeAll{true}}, modifier = Modifier.align( Alignment.End)) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Удалить",
                tint = Color(0xff0025f0)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ){
            OutlinedTextField(
                value = inputText,
                onValueChange = {inputText = it},
                singleLine = true,
                label = {Text("Что купить")},
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
            Button(
                onClick = {
                    val cleanText = inputText.trim()
                    if (cleanText.isNotEmpty()){
                        items.add(0, ShoppingItem(title = cleanText))
                        inputText = ""
                    }
                },
                modifier = Modifier.fillMaxHeight(),
            ) {
                Text("Добавить")
            }
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = {searchQuery = it},
            singleLine = true,
            label = {Text("Поиск")},
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(30.dp)
        ){
            Row(
            ){
                ShopingFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = activeFilter == filter,
                        onClick = { activeFilter = filter },
                        label = {Text(filter.label)}
                    )
                }
            }

            Button(
                onClick = { items.removeAll { it.isBought } },
                enabled = items.any { it.isBought },

            ) {
                Text("Очистить купленное",textAlign = TextAlign.Center)
            }
        }


        Text("Осталось купить: $unpurchasedCount из ${items.size}")

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(
                items = visibleItems,
                key = {it.id}
            ) { item ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = item.isBought,
                            onCheckedChange = { toogleBought(item.id) },
                            modifier = Modifier
                                .weight(1f)
                        )


                        Text(
                            text = item.title,
                            modifier = Modifier.weight(4f),
                            textDecoration = if (item.isBought) {
                                TextDecoration.LineThrough
                            } else {
                                TextDecoration.None
                            }
                        )
                        IconButton(onClick = { items.removeAll { it.id == item.id } },modifier = Modifier.weight(1f)) {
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