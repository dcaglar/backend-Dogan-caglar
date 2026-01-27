package com.ahold.technl.sandbox.infrastructure.config.r2dbc

import java.time.Instant
import org.springframework.data.relational.core.mapping.Column

data class DeliveryPeriodStats(
        @Column("totalCount") val totalCount: Long,
        @Column("firstDeliveryAt") val firstDeliveryAt: Instant?,
        @Column("lastDeliveryAt") val lastDeliveryAt: Instant?
)
