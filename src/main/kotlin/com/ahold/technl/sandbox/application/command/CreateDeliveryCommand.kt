package com.ahold.technl.sandbox.application.command

import com.ahold.technl.sandbox.domain.model.Status
import java.time.Instant

data class CreateDeliveryCommand(
        val vehicleId: String,
        val status: Status,
        val address: String,
        val startedAt: Instant,
        val finishedAt: Instant? = null,
        val id: java.util.UUID? = null
)
