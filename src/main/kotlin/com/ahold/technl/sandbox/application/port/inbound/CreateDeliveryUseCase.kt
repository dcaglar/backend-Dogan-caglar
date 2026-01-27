package com.ahold.technl.sandbox.application.port.inbound

import com.ahold.technl.sandbox.application.command.CreateDeliveryCommand
import com.ahold.technl.sandbox.application.command.DeliveryResult

interface CreateDeliveryUseCase {
    suspend fun execute(command: CreateDeliveryCommand): DeliveryResult
}