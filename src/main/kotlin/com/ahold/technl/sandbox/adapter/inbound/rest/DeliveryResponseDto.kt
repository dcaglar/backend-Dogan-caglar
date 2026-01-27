package com.ahold.technl.sandbox.adapter.inbound.rest

import com.ahold.technl.sandbox.domain.model.Delivery
import com.ahold.technl.sandbox.domain.model.Status
import java.time.Instant
import java.util.UUID

data class DeliveryResponseDto(
        val id: UUID,
        val vehicleId: String,
        val address: String,
        val startedAt: Instant,
        val finishedAt: Instant? = null,
        val status: Status
) {
    companion object {
        fun fromDomain(domain: Delivery): DeliveryResponseDto =
                DeliveryResponseDto(
                        id = domain.id,
                        vehicleId = domain.vehicleId,
                        address = domain.address,
                        startedAt = domain.startedAt,
                        finishedAt = domain.finishedAt,
                        status = domain.status
                )
    }
}