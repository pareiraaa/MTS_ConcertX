package com.concertx.app.model

data class TransactionDetail(
    val transactionId: Int,
    val concertId: Int,
    val quantity: Int,
    val title: String,
    val venue: String,
    val date: String,
    val image: String
)