package com.ahold.technl.sandbox.domain.model

import com.ahold.technl.sandbox.domain.exception.InvalidDeliveryStateException
import com.ahold.technl.sandbox.domain.exception.InvalidInvoiceProcessingException
import com.github.f4b6a3.uuid.UuidCreator
import java.time.Instant
import java.util.UUID
//we are enforcing a strict domain rules,and preventing invalid domain entities  to be even created.
data class Delivery private constructor(
        val id: UUID,
        val vehicleId: String,
        val address: String,
        val status: Status,
        val startedAt: Instant,
        val finishedAt: Instant? = null,
        val invoiceId: String? = null
) {
    init {
        if (status == Status.IN_PROGRESS) {
            if (startedAt.isAfter(Instant.now())) {
                throw InvalidDeliveryStateException(
                        "A delivery in progress cannot have a start timestamp in future"
                )
            }
            if (finishedAt != null) {
                throw InvalidDeliveryStateException(
                        "A delivery in progress cannot have a finished timestamp."
                )
            }
        }

        if (status == Status.DELIVERED) {
            if (finishedAt == null) {
                throw InvalidDeliveryStateException(
                        "A delivered item must have a finished timestamp."
                )
            }
            if (finishedAt.isBefore(startedAt)) {
                throw InvalidDeliveryStateException(
                        "A delivered item's finished timestamp cant be earlier than start timestamp"
                )
            }
        }
    }

    fun processInvoice(invoiceId: String): Delivery {
        if (this.status != Status.DELIVERED) {
            throw InvalidInvoiceProcessingException("Item is not DELIVERED,invalid invoice")
        }
        return this.copy(invoiceId = invoiceId)
    }

    fun completeDelivery(finishedExecutionAt: Instant): Delivery {
        if (this.status == Status.DELIVERED) {
            return this
        }
        return this.copy(status = Status.DELIVERED, finishedAt = finishedExecutionAt)
    }

    companion object {
        fun createNew(
                id: UUID = UuidCreator.getTimeOrderedEpoch(),
                vehicleId: String,
                address: String,
                startedAt: Instant,
                finishedAt: Instant? = null,
                status: Status = Status.IN_PROGRESS,
                invoiceId: String? = null
        ): Delivery {
            return Delivery(
                    id = id,
                    vehicleId = vehicleId,
                    address = address,
                    status = status,
                    startedAt = startedAt,
                    finishedAt = finishedAt,
                    invoiceId = invoiceId
            )
        }
    }
}
