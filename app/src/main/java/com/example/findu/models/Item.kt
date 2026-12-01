package com.example.findu.models

data class Item(
    val itemId: String = "",
    val ownerId: String = "",
    val ownerEmail: String = "",
    val ownerStudentId: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "",
    val status: String = "LOST",
    val location: String = "",
    val dateReported: String = "",
    val isResolved: Boolean = false,
    val claimedBy: String = ""
)