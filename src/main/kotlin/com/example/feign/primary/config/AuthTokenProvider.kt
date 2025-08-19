package com.example.feign.primary.config

import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.web.client.RestTemplateBuilder
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.stereotype.Component
import java.util.concurrent.atomic.AtomicReference

@Component
class AuthTokenProvider(
    private val auth: AuthProperties,
    @Value("\${primary.base-url}") private val baseUrl: String,
    restTemplateBuilder: RestTemplateBuilder,
) {
    private val cachedToken = AtomicReference<String?>(null)
    private val restTemplate = restTemplateBuilder.build()

    fun getToken(): String {
        val existing = cachedToken.get()
        if (!existing.isNullOrBlank()) return existing

        val headers = HttpHeaders().apply {
            set("X-Username", auth.username)
            set("X-Password", auth.password)
        }
        val request = HttpEntity<Unit>(headers)
        val response = restTemplate.exchange("$baseUrl/auth/getToken", HttpMethod.POST, request, String::class.java)
        val token = response.headers.getFirst("X-Auth-Token")
        if (token.isNullOrBlank()) {
            throw IllegalStateException("Login succeeded but X-Auth-Token header is missing")
        }
        cachedToken.set(token)
        return token
    }

    fun clear() {
        cachedToken.set(null)
    }
}
