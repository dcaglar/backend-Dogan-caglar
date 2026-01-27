package com.ahold.technl.sandbox.domain.port

import com.ahold.technl.sandbox.domain.model.Delivery
import com.ahold.technl.sandbox.domain.model.DeliveryStats
import com.ahold.technl.sandbox.domain.model.Status
import java.time.Instant
import java.util.UUID
//gonna use non-blocking calls
interface DeliveryRepository {
    suspend fun save(delivery: Delivery): Delivery
    suspend fun findById(id: UUID): Delivery?
    suspend fun trySave(delivery: Delivery): Boolean
    suspend fun findByBusinessKey(vehicleId: String, startedAt: Instant): Delivery?
    suspend fun updateStatus(id: UUID, status: Status, finishedAt: Instant?): Int
    suspend fun findStatsBetween(start: Instant, end: Instant): DeliveryStats
}
