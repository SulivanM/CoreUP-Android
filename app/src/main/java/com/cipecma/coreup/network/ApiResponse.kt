package com.cipecma.coreup.network

data class ApiResponse<T>(
    val status: String,
    val message: String?,
    val data: T
)
