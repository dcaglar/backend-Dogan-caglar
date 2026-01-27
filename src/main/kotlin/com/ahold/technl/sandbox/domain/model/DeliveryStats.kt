package com.ahold.technl.sandbox.domain.model

import java.time.Instant

data class DeliveryStats(
    val totalCount: Long,
    val firstDeliveryAt: Instant?,
    val lastDeliveryAt: Instant?
)
