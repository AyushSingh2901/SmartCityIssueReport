package com.example.smartcityissuereporting.model

data class Issue(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val location: String = "",
    val status: String = "PENDING",
    val userId: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
