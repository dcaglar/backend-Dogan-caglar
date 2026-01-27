package com.ahold.technl.sandbox.application.service

import com.ahold.technl.sandbox.application.command.CreateDeliveryCommand
import com.ahold.technl.sandbox.application.command.DeliveryResult
import com.ahold.technl.sandbox.application.port.inbound.CreateDeliveryUseCase
import com.ahold.technl.sandbox.domain.model.Delivery
import com.ahold.technl.sandbox.domain.model.Status
import com.ahold.technl.sandbox.domain.port.DeliveryRepository
import com.ahold.technl.sandbox.domain.port.InvoiceGateway
import org.slf4j.LoggerFactory

class CreateDeliveryService(
        private val deliveryRepository: DeliveryRepository,
        private val invoiceGateway: InvoiceGateway
) : CreateDeliveryUseCase {

    private val logger = LoggerFactory.getLogger(javaClass)

    override suspend fun execute(command: CreateDeliveryCommand): DeliveryResult {
        val delivery =
            if (command.id != null) {
                Delivery.createNew(
                    id = command.id,
                    vehicleId = command.vehicleId,
                    address = command.address,
                    startedAt = command.startedAt,
                    finishedAt = command.finishedAt,
                    status = command.status
                )
            } else {
                Delivery.createNew(
                    vehicleId = command.vehicleId,
                    address = command.address,
                    startedAt = command.startedAt,
                    finishedAt = command.finishedAt,
                    status = command.status
                )
            }

        val isNew = deliveryRepository.trySave(delivery)

        if (isNew) {
            if (delivery.status == Status.DELIVERED) {
                invoiceGateway.createInvoice(delivery)
            }
            return DeliveryResult.Created(delivery)
        }

        // Conflict: Delivery with same business key exists.
        logger.warn(
                "Conflict for veh=${delivery.vehicleId}, startedAt=${delivery.startedAt}. Fetching existing."
        )
        // We must return the EXISTING delivery so the client gets the correct ID.
        // Otherwise, we return a transient ID that leads to 404s.
        val existing = deliveryRepository.findByBusinessKey(command.vehicleId, command.startedAt)

        if (existing == null) {
            logger.error(
                    "CRITICAL: Conflict reported but existing delivery not found for veh=${command.vehicleId} at ${command.startedAt}"
            )
            return DeliveryResult.Created(delivery)
        }

        logger.info("Returned EXISTING delivery: ${existing.id} for veh=${existing.vehicleId}")
        return DeliveryResult.Created(existing)
    }
}
