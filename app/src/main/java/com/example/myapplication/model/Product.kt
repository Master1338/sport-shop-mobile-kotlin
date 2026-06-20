package com.example.myapplication.model

data class Product(
    val id: Int,
    val name: String,
    val category: String,
    val price: Double,
    val description: String,
    var isFavorite: Boolean,
    var cartQuantity: Int = 0,
    val imageRes: Int = 0   // R.drawable.*** — хранится как Int-идентификатор ресурса
)