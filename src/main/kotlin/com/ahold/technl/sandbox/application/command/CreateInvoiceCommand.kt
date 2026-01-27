package com.ahold.technl.sandbox.application.command

import java.util.UUID

data class CreateInvoiceCommand(
    val deliveryIds: List<UUID>
)
