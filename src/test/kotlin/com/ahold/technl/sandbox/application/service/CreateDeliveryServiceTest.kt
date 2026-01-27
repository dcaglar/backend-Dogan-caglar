package com.ahold.technl.sandbox.application.service

import com.ahold.technl.sandbox.application.command.CreateDeliveryCommand
import com.ahold.technl.sandbox.application.command.DeliveryResult
import com.ahold.technl.sandbox.domain.model.Status
import com.ahold.technl.sandbox.domain.port.DeliveryRepository
import com.ahold.technl.sandbox.domain.port.InvoiceGateway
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
    private val invoiceGateway = mockk<InvoiceGateway>()
    private val useCase = CreateDeliveryService(deliveryRepository, invoiceGateway)

    @Test
    fun `should create delivery and send invoice for DELIVERED status`() = runBlocking {
        val startedAt = Instant.now().minusSeconds(3600)
        val finishedAt = Instant.now()
        val command = CreateDeliveryCommand("v1", Status.DELIVERED, "Address 1", startedAt, finishedAt)
        
        coEvery { deliveryRepository.trySave(any()) } returns true
        coEvery { invoiceGateway.createInvoice(any()) } returns "inv-123"

        val result = useCase.execute(command)

        assertTrue(result is DeliveryResult.Created)
        val delivery = (result as DeliveryResult.Created).delivery
        assertEquals("v1", delivery.vehicleId)
        assertEquals(Status.DELIVERED, delivery.status)
        coVerify(exactly = 1) { deliveryRepository.trySave(any()) }
        coVerify(exactly = 1) { invoiceGateway.createInvoice(any()) }
    }

    @Test
    fun `should not send invoice for IN_PROGRESS status`() = runBlocking {
        val startedAt = Instant.now().minusSeconds(3600)
        val command = CreateDeliveryCommand("v2", Status.IN_PROGRESS, "Address 2", startedAt)
        
        coEvery { deliveryRepository.trySave(any()) } returns true

        val result = useCase.execute(command)

        assertTrue(result is DeliveryResult.Created)
        val delivery = (result as DeliveryResult.Created).delivery
        assertEquals(Status.IN_PROGRESS, delivery.status)
        coVerify(exactly = 0) { invoiceGateway.createInvoice(any()) }
    }
}