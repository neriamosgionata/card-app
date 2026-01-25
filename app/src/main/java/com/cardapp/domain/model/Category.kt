package com.cardapp.domain.model

import java.util.UUID

data class Category(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val color: Long,
    val icon: String? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    companion object {
        val defaultCategories = listOf(
            Category(
                id = "loyalty",
                name = "Loyalty Cards",
                color = 0xFFE91E63,
                icon = "loyalty"
            ),
            Category(
                id = "tickets",
                name = "Tickets & Events",
                color = 0xFF9C27B0,
                icon = "confirmation_number"
            ),
            Category(
                id = "products",
                name = "Products",
                color = 0xFF2196F3,
                icon = "inventory_2"
            ),
            Category(
                id = "wifi",
                name = "WiFi",
                color = 0xFF4CAF50,
                icon = "wifi"
            ),
            Category(
                id = "contacts",
                name = "Contacts",
                color = 0xFFFF9800,
                icon = "contacts"
            ),
            Category(
                id = "other",
                name = "Other",
                color = 0xFF607D8B,
                icon = "category"
            )
        )
    }
}
