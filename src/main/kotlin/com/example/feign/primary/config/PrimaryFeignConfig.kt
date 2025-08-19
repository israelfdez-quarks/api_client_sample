package com.example.feign.primary.config

import feign.Logger
import feign.RequestInterceptor
import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class PrimaryFeignConfig(
    private val auth: AuthProperties,
    private val tokenProvider: AuthTokenProvider,
) {
    private val log = LoggerFactory.getLogger(PrimaryFeignConfig::class.java)

    @Bean
    fun feignLoggerLevel(): Logger.Level = Logger.Level.BASIC

    @Bean
    fun authHeaderInterceptor(): RequestInterceptor = RequestInterceptor { template ->
        val path = template.path() ?: ""
        if (path.startsWith("/auth/getToken")) {
            // For login endpoint, send username/password headers
            if (auth.username.isNotBlank() && auth.password.isNotBlank()) {
                template.header("X-Username", auth.username)
                template.header("X-Password", auth.password)
            } else {
                log.warn("Auth properties are blank; X-Username/X-Password headers will not be added")
            }
        } else {
            // For all other endpoints, send X-Auth-Token header
            try {
                val token = tokenProvider.getToken()
                template.header("X-Auth-Token", token)
            } catch (ex: Exception) {
                log.error("Failed to obtain auth token: ${ex.message}", ex)
                // Allow request to proceed; server will likely reject with 401
            }
        }
    }
}
