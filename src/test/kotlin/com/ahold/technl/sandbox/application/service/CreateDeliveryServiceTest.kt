package com.ahold.technl.sandbox.application.service

import com.ahold.technl.sandbox.application.command.CreateDeliveryCommand
import com.ahold.technl.sandbox.application.command.DeliveryResult
import com.ahold.technl.sandbox.domain.model.Status
import com.ahold.technl.sandbox.domain.port.DeliveryRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Instant

class CreateDeliveryServiceTest {

    private val deliveryRepository = mockk<DeliveryRepository>()
    private val useCase = CreateDeliveryService(deliveryRepository)

    @Test
    fun `should create delivery with DELIVERED status`() = runBlocking {
        val startedAt = Instant.now().minusSeconds(3600)
        val finishedAt = Instant.now()
        val command = CreateDeliveryCommand("v1", Status.DELIVERED, "Address 1", startedAt, finishedAt)
        
        coEvery { deliveryRepository.trySave(any()) } returns true

        val result = useCase.execute(command)

        assertTrue(result is DeliveryResult.Created)
        val delivery = (result as DeliveryResult.Created).delivery
        assertEquals("v1", delivery.vehicleId)
        assertEquals(Status.DELIVERED, delivery.status)
        coVerify(exactly = 1) { deliveryRepository.trySave(any()) }
    }

    @Test
    fun `should create delivery with IN_PROGRESS status`() = runBlocking {
        val startedAt = Instant.now().minusSeconds(3600)
        val command = CreateDeliveryCommand("v2", Status.IN_PROGRESS, "Address 2", startedAt)
        
        coEvery { deliveryRepository.trySave(any()) } returns true

        val result = useCase.execute(command)

        assertTrue(result is DeliveryResult.Created)
        val delivery = (result as DeliveryResult.Created).delivery
        assertEquals(Status.IN_PROGRESS, delivery.status)
        coVerify(exactly = 1) { deliveryRepository.trySave(any()) }
    }
}