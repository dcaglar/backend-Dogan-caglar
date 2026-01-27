package com.ahold.technl.sandbox.adapter.inbound.rest

import java.util.UUID

data class CreateInvoiceResultDto(
    val deliveryId: UUID,
    val status: Int, // 200, 201, 404, 422, 500, etc.
    val invoiceId: String? = null,
    val error: String? = null
)
