package com.example.feign.primary.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "auth")
data class AuthProperties(
    var username: String = "",
    var password: String = "",
)
