package com.ahold.technl.sandbox.adapter.inbound.rest

import java.util.UUID

data class CreateInvoiceRequestDto(val deliveryIds: List<UUID>)
