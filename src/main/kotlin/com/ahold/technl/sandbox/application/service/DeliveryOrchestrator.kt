package com.ahold.technl.sandbox.application.service

import com.ahold.technl.sandbox.application.command.BusinessSummary
import com.ahold.technl.sandbox.application.command.CreateDeliveryCommand
import com.ahold.technl.sandbox.application.command.DeliveryResult
import com.ahold.technl.sandbox.application.command.CreateInvoiceCommand
import com.ahold.technl.sandbox.application.port.inbound.CreateDeliveryUseCase
import com.ahold.technl.sandbox.application.port.inbound.CreateInvoiceUseCase
import com.ahold.technl.sandbox.application.port.inbound.GetBusinessSummaryUseCase
import java.util.UUID
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

class DeliveryOrchestrator(
    private val createDeliveryUseCase: CreateDeliveryUseCase,
    private val createInvoiceUseCase: CreateInvoiceUseCase,
    private val getBusinessSummaryUseCase: GetBusinessSummaryUseCase
) {

    suspend fun createDelivery(command: CreateDeliveryCommand): DeliveryResult {
        return createDeliveryUseCase.execute(command)
    }

    suspend fun createInvoices(deliveryIds: List<UUID>): List<CreateInvoiceCommand> = coroutineScope {
        deliveryIds.map { id -> async { createInvoiceUseCase.execute(id) } }.awaitAll()
    }

    suspend fun getBusinessSummary(): BusinessSummary {
        return getBusinessSummaryUseCase.execute()
    }
}
