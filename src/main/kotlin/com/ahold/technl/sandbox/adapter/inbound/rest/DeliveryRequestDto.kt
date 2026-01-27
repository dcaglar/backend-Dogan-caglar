package com.ahold.technl.sandbox.adapter.inbound.rest

import com.ahold.technl.sandbox.domain.model.Status
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.time.Instant
import java.util.UUID

data class DeliveryRequestDto(
        @field:NotBlank(message = "Vehicle ID is required") val vehicleId: String,
        @field:NotBlank(message = "Address is required") val address: String,
        val status: Status = Status.IN_PROGRESS,
        @field:NotNull(message = "Start time is required") val startedAt: Instant,
        val finishedAt: Instant? = null,
        val id: UUID? = null
)
