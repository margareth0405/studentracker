package com.example.myfirstapp.ui.models

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * OOP - Polymorphism: 
 * Different status types encapsulated their own display logic (Color, Icon, Label).
 */
sealed class PassStatusType(
    val label: String,
    val color: Color,
    val bgColor: Color,
    val icon: ImageVector
) {
    object InsideCampus : PassStatusType(
        label = "Inside School Campus",
        color = Color(0xFF2E7D32),
        bgColor = Color(0xFFE8F5E9),
        icon = Icons.Default.LocationOn
    )

    object OutsidePerimeter : PassStatusType(
        label = "Outside School Perimeter",
        color = Color.Red,
        bgColor = Color(0xFFFFEBEE),
        icon = Icons.Default.LocationOff
    )

    companion object {
        fun from(isOutside: Boolean): PassStatusType {
            return if (isOutside) OutsidePerimeter else InsideCampus
        }
    }
}

data class PassInfo(
    val passId: Long,
    val title: String,
    val purpose: String,
    val issuedBy: String,
    val date: String,
    val time: String,
    val validUntil: String,
    val status: PassStatusType
)

data class RecentPass(
    val title: String,
    val issuedBy: String,
    val date: String,
    val time: String
)
