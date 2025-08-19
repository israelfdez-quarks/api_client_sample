package com.example.feign.primary

import com.example.feign.primary.config.PrimaryFeignConfig
import com.example.feign.primary.model.InstrumentsDetailsResponse
import com.example.feign.primary.model.InstrumentsResponse
import com.example.feign.primary.model.AccountsResponse
import com.example.feign.primary.model.AccountReportResponse
import org.springframework.cloud.openfeign.FeignClient
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping

@FeignClient(
    name = "primary-client",
    url = "\${primary.base-url}",
    configuration = [PrimaryFeignConfig::class]
)
interface PrimaryClientApi {
    @PostMapping("/auth/getToken")
    fun login(): ResponseEntity<Void>

    @GetMapping("/rest/instruments/all")
    fun instruments(): ResponseEntity<InstrumentsResponse>

    @GetMapping("/rest/instruments/details")
    fun instrumentDetails(): ResponseEntity<InstrumentsDetailsResponse>

    @GetMapping("/rest/accounts")
    fun accounts(): ResponseEntity<AccountsResponse>

    @GetMapping("/rest/risk/accountReport/{account}")
    fun accountReport(@PathVariable("account") account: String): ResponseEntity<AccountReportResponse>
}
