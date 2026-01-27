package com.ahold.technl.sandbox.infrastructure.config.r2dbc

import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.data.r2dbc.DataR2dbcTest
import org.springframework.context.annotation.Import
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.r2dbc.core.await

@DataR2dbcTest
@Import(TestContainerConfig::class)
class DeliveryR2dbcRepositoryIT {

    @Autowired
    private lateinit var deliveryRepository: DeliveryR2dbcRepository

    @Autowired
    private lateinit var databaseClient: DatabaseClient

    @BeforeEach
    fun setUp() = runBlocking {
        databaseClient.sql("DELETE FROM delivery").await()
    }

    @Test
    fun `should insert and find delivery using tryInsert`() = runBlocking {
        val id = UUID.randomUUID()
        val vehicleId = "VEH-123"
        val startedAt = Instant.now().truncatedTo(ChronoUnit.MILLIS)
        
        val inserted = deliveryRepository.tryInsert(
            id = id,
            vehicleId = vehicleId,
            address = "Test Street 1",
            status = "IN_PROGRESS",
            startedAt = startedAt,
            finishedAt = null,
            invoiceId = null
        )

        assertEquals(1, inserted)

        val found = deliveryRepository.findByVehicleIdAndStartedAt(vehicleId, startedAt)
        assertNotNull(found)
        assertEquals(id, found?.id)
        assertEquals(vehicleId, found?.vehicleId)
    }

    @Test
    fun `should not insert duplicate delivery (on conflict do nothing)`() = runBlocking {
        val vehicleId = "VEH-DUP"
        val startedAt = Instant.now().truncatedTo(ChronoUnit.MILLIS)
        
        deliveryRepository.tryInsert(
            id = UUID.randomUUID(),
            vehicleId = vehicleId,
            address = "Test Street 1",
            status = "IN_PROGRESS",
            startedAt = startedAt,
            finishedAt = null,
            invoiceId = null
        )

        val insertedAgain = deliveryRepository.tryInsert(
            id = UUID.randomUUID(),
            vehicleId = vehicleId,
            address = "Test Street 2",
            status = "IN_PROGRESS",
            startedAt = startedAt,
            finishedAt = null,
            invoiceId = null
        )

        assertEquals(0, insertedAgain)
    }

    @Test
    fun `should calculate stats correctly`() = runBlocking {
        val baseTime = Instant.now().truncatedTo(ChronoUnit.DAYS)
        val t1 = baseTime.plus(1, ChronoUnit.HOURS)
        val t2 = baseTime.plus(3, ChronoUnit.HOURS)
        
        deliveryRepository.tryInsert(UUID.randomUUID(), "V1", "Add 1", "DELIVERED", t1, t1.plusSeconds(3600), null)
        deliveryRepository.tryInsert(UUID.randomUUID(), "V2", "Add 2", "DELIVERED", t2, t2.plusSeconds(3600), null)

        val stats = deliveryRepository.findStatsBetween(baseTime, baseTime.plus(1, ChronoUnit.DAYS))
        
        assertEquals(2, stats.totalCount)
        assertEquals(t1, stats.firstDeliveryAt)
        assertEquals(t2, stats.lastDeliveryAt)
    }

    @Test
    fun `should save and find delivery using CrudRepository methods`() = runBlocking {
        val id = UUID.randomUUID()
        val entity = DeliveryR2dbcEntity(
            deliveryId = id,
            vehicleId = "crud-van",
            address = "crud-addr",
            startedAt = Instant.now().truncatedTo(ChronoUnit.MILLIS),
            status = com.ahold.technl.sandbox.domain.model.Status.IN_PROGRESS
        ).apply { markNew() }

        deliveryRepository.save(entity)

        val found = deliveryRepository.findById(id)
        assertNotNull(found)
        assertEquals("crud-van", found?.vehicleId)
    }
}
