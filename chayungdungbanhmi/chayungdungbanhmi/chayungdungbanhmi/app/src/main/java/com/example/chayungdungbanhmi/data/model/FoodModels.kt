package com.example.chayungdungbanhmi.data.model

data class FoodItem(
    val id: String,
    val name: String,
    val description: String,
    val price: Double,
    val rating: Double,
    val time: String,
    val imageRes: Int = android.R.drawable.ic_menu_gallery
)

data class CartItem(
    val item: FoodItem,
    var quantity: Int,
    val selectedToppings: List<String> = emptyList(),
    val extraPrice: Double = 0.0
)

data class OptionItem(
    val name: String,
    val price: Double,
    val defaultChecked: Boolean,
    val imageRes: Int
)

data class DriverInfo(
    val name: String,
    val phone: String,
    val vehicle: String,
    val plate: String,
    val rating: Double,
    val trips: Int,
    val joined: String
)
