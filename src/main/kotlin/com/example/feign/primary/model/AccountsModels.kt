package com.example.feign.primary.model

// Models for /rest/accounts endpoint

data class AccountsResponse(
    val status: String,
    val accounts: List<Account>
)

data class Account(
    val id: Int,
    val name: String,
    val brokerId: Int,
    val status: Boolean
)
