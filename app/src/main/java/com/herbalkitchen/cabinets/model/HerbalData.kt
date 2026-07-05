package com.herbalkitchen.cabinets.model

import androidx.annotation.DrawableRes

data class Herb(
    val id: String,
    val name: String,
    val quantityGrams: Int,
    @DrawableRes val imageResId: Int? = null
)

data class Recipe(
    val id: String,
    val name: String,
    val description: String,
    val ingredients: List<String>,
    val customizable: Boolean = false,
    val optionalAddons: List<String> = emptyList(),
    val activeAddons: List<String> = emptyList(),
    @DrawableRes val imageResId: Int? = null
)

data class NetworkArticle(
    val id: String,
    val title: String,
    val source: String,
    val description: String,
    val articleContent: String,
    @DrawableRes val imageResId: Int? = null
)

data class ScanHistoryEntry(
    val id: String,
    val name: String,
    val timestamp: String,
    val confidence: Int,
    @DrawableRes val imageResId: Int? = null,
    val bitmap: android.graphics.Bitmap? = null,
    val gramsAdded: Int = 90
)
