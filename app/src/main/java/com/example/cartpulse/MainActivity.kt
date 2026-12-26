package com.example.cartpulse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import com.example.cartpulse.ui.components.ClearAllDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.cartpulse.ui.components.ShoppingItemCard
import com.example.cartpulse.ui.state.CartPulseUiState
import kotlinx.coroutines.launch

private val CartPulseColorScheme = lightColorScheme(
    primary = Color(0xFF2E6F40),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD4ECD9),
    onPrimaryContainer = Color(0xFF0F2B17),
    secondaryContainer = Color(0xFFE8EFE9),
    onSecondaryContainer = Color(0xFF191C19),
    background = Color(0xFFF6F8F5),
    onBackground = Color(0xFF191C19),
    surface = Color(0xFFF6F8F5),
    onSurface = Color(0xFF191C19),
    surfaceVariant = Color(0xFFE3E7E3),
    onSurfaceVariant = Color(0xFF525A53),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = CartPulseColorScheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CartPulseScreen()
                }
            }
        }
    }
}

@Composable
fun CartPulseScreen() {
    val context = LocalContext.current
    val dao = remember { AppDatabase.get(context).noteDao() }
    val scope = rememberCoroutineScope()

    var uiState by remember { mutableStateOf(CartPulseUiState()) }

    suspend fun refreshItems() {
        val latest = dao.getAll()
        uiState = uiState.copy(items = latest)
    }

    fun addCurrentItem() {
        val cleanText = uiState.inputText.trim()
        if (cleanText.isNotEmpty()) {
            scope.launch {
                dao.addItem(ShoppingItem(title = cleanText))
                refreshItems()
                uiState = uiState.copy(inputText = "")
            }
        }
    }

    LaunchedEffect(Unit) {
        refreshItems()
    }

    fun toggleBought(item: ShoppingItem) {
        val update = item.copy(isBought = !item.isBought)
        scope.launch {
            dao.updateItem(update)
            refreshItems()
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
        IconButton(
            onClick = {
                if (uiState.items.isNotEmpty()) {
                    uiState = uiState.copy(showClearAllDialog = true)
                }
            },
            enabled = uiState.items.isNotEmpty(),
            modifier = Modifier.align(Alignment.End)
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Удалить весь список",
                tint = if (uiState.items.isNotEmpty()) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                }
            )
        }

        if (uiState.showClearAllDialog) {
            ClearAllDialog(
                itemCount = uiState.items.size,
                onConfirm = {
                    uiState = uiState.copy(showClearAllDialog = false)
                    scope.launch {
                        dao.clearAll()
                        refreshItems()
                    }
                },
                onDismiss = {
                    uiState = uiState.copy(showClearAllDialog = false)
                }
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = uiState.inputText,
                onValueChange = { uiState = uiState.copy(inputText = it) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { addCurrentItem() }),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Добавление"
                    )
                },
                label = { Text("Что купить") },
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = { addCurrentItem() },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxHeight()
            ) {
                Text("Добавить")
            }
        }

        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = { uiState = uiState.copy(searchQuery = it) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Поиск"
                )
            },
            trailingIcon = {
                if (uiState.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { uiState = uiState.copy(searchQuery = "") }) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Стереть строку поиска"
                        )
                    }
                }
            },
            label = { Text("Поиск") },
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ShopingFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = uiState.activeFilter == filter,
                        onClick = { uiState = uiState.copy(activeFilter = filter) },
                        label = { Text(filter.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }
            if (uiState.hasBoughtItems) {
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            dao.deleteBought()
                            refreshItems()
                        }
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Очистить купленное", textAlign = TextAlign.Center)
                }
            }
        }

        Text(
            text = "Осталось купить: ${uiState.unpurchasedCount} из ${uiState.items.size}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (uiState.visibleItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (uiState.items.isEmpty()) "Список пуст" else "Ничего не найдено",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = uiState.visibleItems,
                    key = { it.id }
                ) { item ->
                    ShoppingItemCard(
                        item = item,
                        onToggleBought = { toggleBought(it) },
                        onDelete = { target ->
                            scope.launch {
                                dao.deleteById(target.id)
                                refreshItems()
                            }
                        }
                    )
                }
            }
        }
    }
}