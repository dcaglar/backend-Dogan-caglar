package com.ahold.technl.sandbox.application.service

import com.ahold.technl.sandbox.application.command.CreateInvoiceCommand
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
    override suspend fun execute(deliveryId: UUID): CreateInvoiceCommand {
        return try {
            // STEP A: Fetch from DB
            val delivery =
                    deliveryRepository.findById(deliveryId)
                            ?: return CreateInvoiceCommand(deliveryId, 404, error = "Delivery not found")

            // Validation logic
            if (delivery.status != Status.DELIVERED) {
                return CreateInvoiceCommand(deliveryId, 422, error = "Delivery not finished")
            }
            if (delivery.invoiceId != null) {
                return CreateInvoiceCommand(deliveryId, 200, invoiceId = delivery.invoiceId) // Idempotency
            }

            // STEP B: Call External API
            val invoiceId = invoiceGateway.createInvoice(delivery)

            // STEP C: Update DB
            val updated = delivery.processInvoice(invoiceId = invoiceId!!)
            deliveryRepository.save(updated)

            CreateInvoiceCommand(deliveryId, 201, invoiceId = invoiceId)
        } catch (e: Exception) {
            // Catch unexpected errors
            CreateInvoiceCommand(deliveryId, 500, error = e.message)
        }
    }
}
