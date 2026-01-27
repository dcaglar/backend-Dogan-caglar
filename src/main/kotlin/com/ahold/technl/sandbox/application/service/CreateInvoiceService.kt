package com.ahold.technl.sandbox.application.service

import com.ahold.technl.sandbox.application.command.InvoiceResult
import com.ahold.technl.sandbox.application.port.inbound.CreateInvoiceUseCase
import com.ahold.technl.sandbox.domain.model.Status
import com.ahold.technl.sandbox.domain.port.DeliveryRepository
import com.ahold.technl.sandbox.domain.port.InvoiceGateway
import java.util.UUID

class CreateInvoiceService(
        private val deliveryRepository: DeliveryRepository,
        private val invoiceGateway: InvoiceGateway
) : CreateInvoiceUseCase {

    /**
     * Pure business logic for processing single invoice-no technical or infrasracture related
     * details.
     */
    override suspend fun execute(deliveryId: UUID): InvoiceResult {
        return try {
            // STEP A: Fetch from DB
            val delivery =
                    deliveryRepository.findById(deliveryId)
                            ?: return InvoiceResult(deliveryId, 404, error = "Delivery not found")

            // Validation logic
            if (delivery.status != Status.DELIVERED) {
                return InvoiceResult(deliveryId, 422, error = "Delivery not finished")
            }
            if (delivery.invoiceId != null) {
                return InvoiceResult(deliveryId, 200, invoiceId = delivery.invoiceId) // Idempotency
            }

            // STEP B: Call External API
            val invoiceId = invoiceGateway.createInvoice(delivery)

            // STEP C: Update DB
            val updated = delivery.copy(invoiceId = invoiceId)
            deliveryRepository.save(updated)

            InvoiceResult(deliveryId, 201, invoiceId = invoiceId)
        } catch (e: Exception) {
            // Catch unexpected errors
            InvoiceResult(deliveryId, 500, error = e.message)
        }
    }
}
