package com.ahold.technl.sandbox.domain.port

import com.ahold.technl.sandbox.domain.model.Delivery

interface InvoiceGateway {
    //also gonna use asynchronos processing
    suspend fun createInvoice(delivery: Delivery): String?
}
