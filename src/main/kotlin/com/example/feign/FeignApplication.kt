package com.example.feign

import com.example.feign.primary.config.AuthProperties
import org.slf4j.LoggerFactory
import org.springframework.boot.CommandLineRunner
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.runApplication
import org.springframework.cloud.openfeign.EnableFeignClients
import com.example.feign.primary.PrimaryClient
import com.example.feign.primary.PrimaryClientApi

@SpringBootApplication
@EnableFeignClients(clients = [PrimaryClientApi::class])
@EnableConfigurationProperties(AuthProperties::class)
class FeignApplication(
    private val client: PrimaryClient,
    private val auth: AuthProperties,
) : CommandLineRunner {
    private val logger = LoggerFactory.getLogger(FeignApplication::class.java)

    override fun run(vararg args: String) {
        logger.info("Application started with arguments: ${args.joinToString()}")
        if (args.isEmpty()) {
            printUsage()
            return
        }
        when (args[0].lowercase()) {
            "login" -> {
                if (auth.username.isBlank() || auth.password.isBlank()) {
                    logger.error("auth.username or auth.password is blank; cannot perform login")
                    return
                }
                try {
                    val token = client.login()
                    println("Login successful. Token: $token")
                } catch (ex: Exception) {
                    logger.error("Login failed: ${ex.message}", ex)
                }
            }
            "instruments" -> {
                try {
                    val result = client.getInstruments()
                    println("Status: ${result.status}")
                    println("Instruments count: ${result.instruments.size}")
                    println("Instruments: ${result.instruments.joinToString()}")
                } catch (ex: Exception) {
                    logger.error("Fetching instruments failed: ${ex.message}", ex)
                }
            }
            "instruments_details", "details" -> {
                try {
                    val result = client.getInstrumentDetails()
                    println("Status: ${result.status}")
                    println("Details count: ${result.instruments.size}")
                    // Print a concise summary of first few instruments to avoid huge output
                    val preview = result.instruments.take(3)
                    println("First ${preview.size} instrument(s):")
                    preview.forEachIndexed { idx, it ->
                        println("#${idx + 1}: description='${it.securityDescription}', symbol='${it.instrumentId?.symbol}', cficode='${it.cficode}'")
                    }
                    if (result.instruments.size > preview.size) {
                        println("...and ${result.instruments.size - preview.size} more")
                    }
                } catch (ex: Exception) {
                    logger.error("Fetching instrument details failed: ${ex.message}", ex)
                }
            }
            "accounts" -> {
                try {
                    val result = client.getAccounts()
                    println("Status: ${result.status}")
                    println("Accounts count: ${result.accounts.size}")
                    val preview = result.accounts.take(5)
                    println("First ${preview.size} account(s):")
                    preview.forEachIndexed { idx, it ->
                        println("#${idx + 1}: id=${it.id}, name='${it.name}', brokerId=${it.brokerId}, status=${it.status}")
                    }
                    if (result.accounts.size > preview.size) {
                        println("...and ${result.accounts.size - preview.size} more")
                    }
                } catch (ex: Exception) {
                    logger.error("Fetching accounts failed: ${ex.message}", ex)
                }
            }
            "account_report", "accountreport" -> {
                if (args.size < 2) {
                    println("Usage: account_report <account>")
                } else {
                    val account = args[1]
                    try {
                        val result = client.getAccountReport(account)
                        println("Status: ${result.status}")
                        val data = result.accountData
                        println("Account: ${data.accountName}")
                        println("Last calculation: ${formatEpoch(data.lastCalculation)}")
                        println("Portfolio: ${data.portfolio}")
                        println("Available to Collateral: ${data.availableToCollateral}")
                        val reports = data.detailedAccountReports ?: emptyMap()
                        println("Detailed reports count: ${reports.size}")
                        reports.entries.sortedBy { it.key }.forEach { (k, v) ->
                            val cashTotal = v.availableToOperate?.cash?.totalCash
                            val totalAvail = v.availableToOperate?.total
                            println(" - [$k] settlementDate=${v.settlementDate}, cash.totalCash=$cashTotal, availableToOperate.total=$totalAvail")
                        }
                    } catch (ex: Exception) {
                        logger.error("Fetching account report failed: ${ex.message}", ex)
                    }
                }
            }
            "help", "--help", "-h" -> printUsage()
            else -> {
                println("Unknown command: ${args[0]}")
                printUsage()
            }
        }
    }

    private fun printUsage() {
        println("Usage: java -jar app.jar <command>")
        println("Commands:")
        println("  login                - Authenticate using configured credentials and print token")
        println("  instruments          - Fetch /rest/instruments/all and print a summary")
        println("  instruments_details  - Fetch /rest/instruments/details and print a brief preview (alias: details)")
        println("  accounts             - Fetch /rest/accounts and print a brief preview")
        println("  account_report <acc> - Fetch /rest/risk/accountReport/{account} and print a summary (alias: accountReport)")
        println("Note: Configure primary.base-url, auth.username, auth.password in application.properties or as environment variables.")
    }

    private fun formatEpoch(millis: Long?): String {
        return if (millis == null) {
            "(none)"
        } else try {
            val zdt = java.time.Instant.ofEpochMilli(millis).atZone(java.time.ZoneId.systemDefault())
            val local = zdt.toLocalDateTime()
            "$local (${zdt.zone.id})"
        } catch (e: Exception) {
            millis.toString()
        }
    }
}

fun main(args: Array<String>) {
    runApplication<FeignApplication>(*args)
}


