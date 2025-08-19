package com.example.feign.primary.model

import java.math.BigDecimal

// Models for /rest/risk/accountReport/{account}

data class AccountReportResponse(
    val status: String,
    val accountData: AccountReportData
)

// Top-level account report data

data class AccountReportData(
    val accountName: String?,
    val collateral: BigDecimal?,
    val margin: BigDecimal?,
    val availableToCollateral: BigDecimal?,
    val detailedAccountReports: Map<String, DetailedAccountReport>?,
    val hasError: Boolean?,
    val lastCalculation: Long?,
    val portfolio: BigDecimal?,
    val ordersMargin: BigDecimal?,
    val currentCash: BigDecimal?,
    val dailyDiff: BigDecimal?,
    val uncoveredMargin: BigDecimal?
)

// Each entry inside detailedAccountReports (keys like "0", "1", ...)

data class DetailedAccountReport(
    val currencyBalance: CurrencyBalance?,
    val availableToOperate: AvailableToOperate?,
    val settlementDate: Long?
)

// Currency balance section

data class CurrencyBalance(
    val detailedCurrencyBalance: Map<String, ConsumedAvailable>?
)

// Map value describing consumed/available for a currency

data class ConsumedAvailable(
    val consumed: BigDecimal?,
    val available: BigDecimal?
)

// Available to operate section

data class AvailableToOperate(
    val cash: Cash?,
    val movements: BigDecimal?,
    val credit: BigDecimal?, // May be absent per example; keep nullable
    val total: BigDecimal?,
    val pendingMovements: BigDecimal?
)

// Cash detail

data class Cash(
    val totalCash: BigDecimal?,
    val detailedCash: Map<String, BigDecimal>?
)
