package com.ahold.technl.sandbox.application.command

import java.util.UUID

/**
 * Data class for granular reporting of individual invoice processing results.
 * Used for HTTP 207 Multi-Status responses.
 */
data class CreateInvoiceCommand(
    val deliveryId: UUID,
    val status: Int, // 200, 201, 404, 422, 500, etc.
    val invoiceId: String? = null,
    val error: String? = null
)
