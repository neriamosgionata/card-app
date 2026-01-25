package com.cardapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.cardapp.domain.model.Category

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val color: Long,
    val icon: String?,
    val createdAt: Long
) {
    fun toDomain(): Category = Category(
        id = id,
        name = name,
        color = color,
        icon = icon,
        createdAt = createdAt
    )

    companion object {
        fun fromDomain(category: Category): CategoryEntity = CategoryEntity(
            id = category.id,
            name = category.name,
            color = category.color,
            icon = category.icon,
            createdAt = category.createdAt
        )
    }
}
