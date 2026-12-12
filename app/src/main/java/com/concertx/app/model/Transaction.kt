package com.concertx.app.model

data class Transaction(
    val id: Int = 0,
    val userId: Int,
    val concertId: Int,
    val quantity: Int
)