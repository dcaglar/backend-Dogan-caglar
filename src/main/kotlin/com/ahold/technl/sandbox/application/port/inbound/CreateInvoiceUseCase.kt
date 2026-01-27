package com.ahold.technl.sandbox.application.port.inbound

import com.ahold.technl.sandbox.application.command.CreateInvoiceCommand
import java.util.UUID

interface CreateInvoiceUseCase {
    /** Executes the business logic for creating an invoice for a single delivery. */
    suspend fun execute(deliveryId: UUID): CreateInvoiceCommand
}
