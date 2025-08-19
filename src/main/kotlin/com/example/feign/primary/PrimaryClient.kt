package com.example.feign.primary

import com.example.feign.primary.model.InstrumentsDetailsResponse
import com.example.feign.primary.model.InstrumentsResponse
import com.example.feign.primary.model.AccountsResponse
import com.example.feign.primary.model.AccountReportResponse
import org.springframework.stereotype.Component

@Component
class PrimaryClient(
    private val api: PrimaryClientApi
) {
    fun login(): String {
        // Credentials are added via RequestInterceptor; just call the API.
        val response = api.login()
        val token = response.headers.getFirst("X-Auth-Token")
        return token ?: throw IllegalStateException("Login succeeded but X-Auth-Token header is missing")
    }

    fun getInstruments(): InstrumentsResponse {
        val response = api.instruments()
        return response.body ?: throw IllegalStateException("Instruments response body is null")
    }

    fun getInstrumentDetails(): InstrumentsDetailsResponse {
        val response = api.instrumentDetails()
        return response.body ?: throw IllegalStateException("Instrument details response body is null")
    }

    fun getAccounts(): AccountsResponse {
        val response = api.accounts()
        return response.body ?: throw IllegalStateException("Accounts response body is null")
    }

    fun getAccountReport(account: String): AccountReportResponse {
        val response = api.accountReport(account)
        return response.body ?: throw IllegalStateException("Account report response body is null")
    }
}
