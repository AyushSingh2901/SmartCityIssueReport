package com.example.smartcityissuereporting.model

data class UpdateStatusRequest(
    val issueId: String,
    val status: String
)
