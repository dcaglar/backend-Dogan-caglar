package com.ahold.technl.sandbox.adapter.outbound.persistence

import com.ahold.technl.sandbox.domain.model.Delivery
import com.ahold.technl.sandbox.domain.model.DeliveryStats
import com.ahold.technl.sandbox.domain.model.Status
import com.ahold.technl.sandbox.domain.port.DeliveryRepository
import com.ahold.technl.sandbox.infrastructure.config.r2dbc.DeliveryR2dbcEntity
import com.ahold.technl.sandbox.infrastructure.config.r2dbc.DeliveryR2dbcRepository
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Repository
import java.time.Instant
import java.util.*

@Repository
class DeliveryRepositoryAdapter(private val repository: DeliveryR2dbcRepository) :
        DeliveryRepository {

    private val logger = LoggerFactory.getLogger(javaClass)

    // Global semaphore for DB access from this adapter
    private val dbSemaphore = Semaphore(20)

    override suspend fun save(delivery: Delivery): Delivery =
            dbSemaphore.withPermit {
                // We need to determine if this is an INSERT or UPDATE
                // For simple save scenarios in tests/UseCases, we might check existence
                // OR rely on the fact that if we are calling save(), we might intend an upsert.
                // However, R2DBC doesn't do upsert automatically without isNew logic.

                val existing = repository.findById(delivery.id)
                val isNew = existing == null

                repository.save(DeliveryR2dbcEntity.fromDomain(delivery, isNew))
                return@withPermit delivery
            }

    override suspend fun findById(id: UUID): Delivery? =
            dbSemaphore.withPermit {
                return@withPermit repository.findById(id)?.toDomain()
            }

    override suspend fun trySave(delivery: Delivery): Boolean {
        // tryInsert uses a custom SQL query with ON CONFLICT DO NOTHING, so we don't need
        // Persistable logic here.
        val rowsAffected =
                repository.tryInsert(
                        id = delivery.id,
                        vehicleId = delivery.vehicleId,
                        address = delivery.address,
                        status = delivery.status.name,
                        startedAt = delivery.startedAt,
                        finishedAt = delivery.finishedAt,
                        invoiceId = delivery.invoiceId
                )
        if (rowsAffected == 0) {
            logger.warn("tryInsert returned 0 rows affected for veh=${delivery.vehicleId}, startedAt=${delivery.startedAt}. Database believes this is a conflict.")
        }
        return rowsAffected == 1
    }

    override suspend fun findByBusinessKey(vehicleId: String, startedAt: Instant): Delivery? {
        return repository.findByVehicleIdAndStartedAt(vehicleId, startedAt)?.toDomain()
    }

    override suspend fun updateStatus(id: UUID, status: Status, finishedAt: Instant?): Int {
        val existing = repository.findById(id) ?: return 0
        val updated =
                DeliveryR2dbcEntity(
                        deliveryId = existing.getId(),
                        vehicleId = existing.vehicleId,
                        status = status,
                        address = existing.address,
                        startedAt = existing.startedAt,
                        finishedAt = finishedAt
                )
        // This is an update, so isNewRecord defaults to false, which is correct
        repository.save(updated)
        return 1
    }

    override suspend fun findStatsBetween(start: Instant, end: Instant): DeliveryStats {
        val stats = repository.findStatsBetween(start, end)
        return DeliveryStats(
            totalCount = stats.totalCount,
            firstDeliveryAt = stats.firstDeliveryAt,
            lastDeliveryAt = stats.lastDeliveryAt
        )
    }
}
