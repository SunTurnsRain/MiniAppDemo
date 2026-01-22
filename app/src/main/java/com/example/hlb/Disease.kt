package com.example.hlb

data class Disease(
    val id: String = System.currentTimeMillis().toString(),
    val diseaseName: String,
    val diagnosis: String,
    val medication: String,
    val reminder: String,
    val timestamp: Long = System.currentTimeMillis()
)