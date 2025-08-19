package com.example.feign.primary.model

import java.math.BigDecimal

// Existing simplified instruments list response

data class InstrumentsResponse(
    val status: String,
    val instruments: List<Instrument>
)

data class Instrument(
    val instrumentId: InstrumentId,
    val cficode: String
)

data class InstrumentId(
    val marketId: String,
    val symbol: String
)

// New detailed instruments response and models for /rest/instruments/details

data class InstrumentsDetailsResponse(
    val status: String,
    val instruments: List<InstrumentDetails>
)

data class InstrumentDetails(
    val symbol: String?,
    val segment: Segment?,
    val lowLimitPrice: BigDecimal?,
    val highLimitPrice: BigDecimal?,
    val minPriceIncrement: BigDecimal?,
    val minTradeVol: BigDecimal?,
    val maxTradeVol: BigDecimal?,
    val tickSize: BigDecimal?,
    val contractMultiplier: BigDecimal?,
    val roundLot: BigDecimal?,
    val priceConvertionFactor: BigDecimal?,
    val maturityDate: String?,
    val currency: String?,
    val orderTypes: List<String>?,
    val timesInForce: List<String>?,
    val securityType: String?,
    val settlType: String?,
    val instrumentPricePrecision: Int?,
    val instrumentSizePrecision: Int?,
    val securityId: String?,
    val securityIdSource: String?,
    val securityDescription: String?,
    val tickPriceRanges: Map<String, TickPriceRange>?,
    val strike: BigDecimal?,
    val underlying: String?,
    val cficode: String?,
    val instrumentId: InstrumentId?
)

data class Segment(
    val marketSegmentId: String?,
    val marketId: String?
)

data class TickPriceRange(
    val lowerLimit: BigDecimal?,
    val upperLimit: BigDecimal?,
    val tick: BigDecimal?
)
