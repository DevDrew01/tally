package com.example.tally.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.tally.ui.theme.*

@Entity(tableName = "categories")
data class Category(
    @PrimaryKey
    val name: String,
    val iconName: String,
    val colorValue: Long,
    val isCustom: Boolean = false
) {
    val color: Color get() = Color(colorValue.toULong())
    
    val icon: ImageVector get() = when (iconName) {
        "Restaurant" -> Icons.Default.Restaurant
        "DirectionsBus" -> Icons.Default.DirectionsBus
        "ReceiptLong" -> Icons.AutoMirrored.Filled.ReceiptLong
        "ConfirmationNumber" -> Icons.Default.ConfirmationNumber
        "LocalMall" -> Icons.Default.LocalMall
        "MedicalServices" -> Icons.Default.MedicalServices
        "School" -> Icons.Default.School
        "Home" -> Icons.Default.Home
        "DirectionsCar" -> Icons.Default.DirectionsCar
        "FitnessCenter" -> Icons.Default.FitnessCenter
        "Language" -> Icons.Default.Language
        "Payments" -> Icons.Default.Payments
        else -> Icons.Default.Category
    }

    companion object {
        val defaultCategories = listOf(
            Category("Food", "Restaurant", CatFood.value.toLong()),
            Category("Transport", "DirectionsBus", CatTransport.value.toLong()),
            Category("Bills", "ReceiptLong", CatBills.value.toLong()),
            Category("Entertainment", "ConfirmationNumber", CatOther.value.toLong()),
            Category("Shopping", "LocalMall", CatShopping.value.toLong()),
            Category("Health", "MedicalServices", CatHealth.value.toLong())
        )
    }
}
