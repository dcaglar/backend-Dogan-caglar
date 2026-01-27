package com.ahold.technl.sandbox.domain.model

import com.ahold.technl.sandbox.domain.exception.InvalidDeliveryStateException
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

class DeliveryTest {

    private val fixedId = UUID.randomUUID()
    private val fixedVehicleId = "AHV-123"
    private val fixedAddress = "Teststraat 1"

    // A time in the past (e.g., 1 hour ago)
    private val oneHourAgo = Instant.now().minus(1, ChronoUnit.HOURS)

    // A time in the future (e.g., 1 hour from now)
    private val oneHourAfter = Instant.now().plus(1, ChronoUnit.HOURS)

    @Test
    fun `should create delivery successfully when status is IN_PROGRESS and finishedAt is null`() {
        val delivery = Delivery.createNew(
            id = fixedId,
            vehicleId = fixedVehicleId,
            status = Status.IN_PROGRESS,
            address = fixedAddress,
            startedAt = oneHourAgo,
            finishedAt = null
        )

        assertEquals(oneHourAgo, delivery.startedAt)
        assertNotNull(delivery)
        assertEquals(Status.IN_PROGRESS, delivery.status)
        assertEquals(null, delivery.finishedAt)
    }

    @Test
    fun `should throw Exception when startdate in future`() {
        val exception = assertThrows(InvalidDeliveryStateException::class.java) {
            Delivery.createNew(
                id = fixedId,
                vehicleId = fixedVehicleId,
                status = Status.IN_PROGRESS,
                address = fixedAddress,
                startedAt = oneHourAfter,
                finishedAt = null
            )
        }
        assertEquals("A delivery in progress cannot have a start timestamp in future", exception.message)
    }

    @Test
    fun `should throw exception when status is IN_PROGRESS but finishedAt is provided`() {
        val exception = assertThrows(InvalidDeliveryStateException::class.java) {
            Delivery.createNew(
                id = fixedId,
                vehicleId = fixedVehicleId,
                status = Status.IN_PROGRESS,
                address = fixedAddress,
                startedAt = oneHourAgo,
                finishedAt = oneHourAfter
            )
        }

        assertEquals("A delivery in progress cannot have a finished timestamp.", exception.message)
    }

    @Test
    fun `should create delivery successfully when status is DELIVERED and finishedAt is provided`() {
        val delivery = Delivery.createNew(
            id = fixedId,
            vehicleId = fixedVehicleId,
            status = Status.DELIVERED,
            address = fixedAddress,
            startedAt = oneHourAgo,
            finishedAt = oneHourAfter
        )

        assertNotNull(delivery)
        assertEquals(Status.DELIVERED, delivery.status)
        assertEquals(oneHourAfter, delivery.finishedAt)
    }

    @Test
    fun `should throw exception when status is DELIVERED but finishedAt is before startedAt`() {
        val exception = assertThrows(InvalidDeliveryStateException::class.java) {
            Delivery.createNew(
                id = fixedId,
                vehicleId = fixedVehicleId,
                status = Status.DELIVERED,
                address = fixedAddress,
                startedAt = oneHourAfter,
                finishedAt = oneHourAgo
            )
        }
        assertEquals("A delivered item's finished timestamp cant be earlier than start timestamp", exception.message)
    }

    @Test
    fun `should throw exception when status is DELIVERED but finishedAt is null`() {
        val exception = assertThrows(InvalidDeliveryStateException::class.java) {
            Delivery.createNew(
                id = fixedId,
                vehicleId = fixedVehicleId,
                status = Status.DELIVERED,
                address = fixedAddress,
                startedAt = oneHourAgo,
                finishedAt = null
            )
        }
        assertEquals("A delivered item must have a finished timestamp.", exception.message)
    }
}