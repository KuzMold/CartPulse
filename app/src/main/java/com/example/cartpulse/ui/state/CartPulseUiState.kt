package com.example.cartpulse.ui.state

import com.example.cartpulse.ShopingFilter
import com.example.cartpulse.ShoppingItem

data class CartPulseUiState(
    val items: List<ShoppingItem> = emptyList(),
    val inputText: String = "",
    val searchQuery: String = "",
    val activeFilter: ShopingFilter = ShopingFilter.All,
    val showClearAllDialog: Boolean = false
) {
    val visibleItems: List<ShoppingItem>
        get() {
            val query = searchQuery.trim()
            return items.filter { item ->
                val matchesFilter = when (activeFilter) {
                    ShopingFilter.All -> true
                    ShopingFilter.Active -> !item.isBought
                    ShopingFilter.Done -> item.isBought
                }
                val matchesSearch = query.isEmpty() || item.title.contains(query, ignoreCase = true)
                matchesFilter && matchesSearch
            }
        }

    val unpurchasedCount: Int
        get() = items.count { !it.isBought }

    val hasBoughtItems: Boolean
        get() = items.any { it.isBought }
}