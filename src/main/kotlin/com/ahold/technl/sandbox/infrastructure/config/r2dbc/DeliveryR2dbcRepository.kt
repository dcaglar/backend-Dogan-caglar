package com.ahold.technl.sandbox.infrastructure.config.r2dbc

import java.time.Instant
import java.util.UUID
import org.springframework.data.r2dbc.repository.Modifying
import org.springframework.data.r2dbc.repository.Query
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface DeliveryR2dbcRepository : CoroutineCrudRepository<DeliveryR2dbcEntity, UUID> {

    @Modifying
    @Query(
            """
        INSERT INTO delivery (id, vehicle_id, address, status, started_at, finished_at, invoice_id)
        VALUES (:id, :vehicleId, :address, :status, CAST(:startedAt AS TIMESTAMPTZ), CAST(:finishedAt AS TIMESTAMPTZ), :invoiceId)
        ON CONFLICT (vehicle_id, started_at) DO NOTHING
    """
    )
    suspend fun tryInsert(
            @Param("id") id: UUID,
            @Param("vehicleId") vehicleId: String,
            @Param("address") address: String,
            @Param("status") status: String,
            @Param("startedAt") startedAt: Instant,
            @Param("finishedAt") finishedAt: Instant?,
            @Param("invoiceId") invoiceId: String?
    ): Int

    suspend fun findByVehicleIdAndStartedAt(
            vehicleId: String,
            startedAt: Instant
    ): DeliveryR2dbcEntity?

    @Query(
            """
        SELECT 
            COUNT(*) as totalCount,
            MIN(started_at) as firstDeliveryAt,
            MAX(started_at) as lastDeliveryAt
        FROM delivery 
        WHERE started_at >= CAST(:start AS TIMESTAMPTZ) AND started_at < CAST(:end AS TIMESTAMPTZ)

    """
    )
    suspend fun findStatsBetween(
            @Param("start") start: Instant,
            @Param("end") end: Instant
    ): DeliveryPeriodStats
}
