package com.ahold.technl.sandbox.infrastructure.config.r2dbc

import com.ahold.technl.sandbox.domain.model.Delivery
import com.ahold.technl.sandbox.domain.model.Status
import java.time.Instant
import java.util.UUID
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Transient
import org.springframework.data.domain.Persistable
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table

@Table("delivery")
class DeliveryR2dbcEntity(
        @Id @Column("id") private val deliveryId: UUID,
        @Column("vehicle_id") val vehicleId: String,
        val status: Status,
        val address: String,
        @Column("started_at") val startedAt: Instant,
        @Column("finished_at") val finishedAt: Instant? = null,
        @Column("invoice_id") val invoiceId: String? = null
) : Persistable<UUID> {

    @Transient private var isNewRecord: Boolean = false

    override fun getId(): UUID = deliveryId
    override fun isNew(): Boolean = isNewRecord

    fun markNew() {
        this.isNewRecord = true
    }

    companion object {
        fun fromDomain(domain: Delivery, isNew: Boolean = false): DeliveryR2dbcEntity {
            val entity =
                    DeliveryR2dbcEntity(
                            deliveryId = domain.id,
                            vehicleId = domain.vehicleId,
                            status = domain.status,
                            address = domain.address,
                            startedAt = domain.startedAt,
                            finishedAt = domain.finishedAt,
                            invoiceId = domain.invoiceId
                    )
            if (isNew) entity.markNew()
            return entity
        }
    }

    fun toDomain(): Delivery {
        return Delivery.createNew(
                id = deliveryId,
                vehicleId = vehicleId,
                status = status,
                address = address,
                startedAt = startedAt,
                finishedAt = finishedAt,
                invoiceId = invoiceId
        )
    }
}
