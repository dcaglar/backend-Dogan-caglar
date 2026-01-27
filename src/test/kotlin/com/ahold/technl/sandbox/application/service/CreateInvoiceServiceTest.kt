package com.ahold.technl.sandbox.application.service

import com.ahold.technl.sandbox.domain.model.Delivery
import com.ahold.technl.sandbox.domain.model.Status
import com.ahold.technl.sandbox.domain.port.DeliveryRepository
import com.ahold.technl.sandbox.domain.port.InvoiceGateway
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

class CreateInvoiceServiceTest {

    private val deliveryRepository = mockk<DeliveryRepository>()
    private val invoiceGateway = mockk<InvoiceGateway>()
    private val useCase = CreateInvoiceService(deliveryRepository, invoiceGateway)

    @Test
    fun `should process single invoice and return Success`() = runBlocking {
        val id = UUID.randomUUID()
        val d = Delivery.createNew(id = id, vehicleId = "v1", address = "a1", startedAt = Instant.now(), status = Status.DELIVERED, finishedAt = Instant.now())

        coEvery { deliveryRepository.findById(id) } returns d
        coEvery { invoiceGateway.createInvoice(any()) } returns "inv-123"
        coEvery { deliveryRepository.save(any()) } returns d

        val result = useCase.execute(id)

        assertEquals(201, result.status)
        assertEquals("inv-123", result.invoiceId)
        
        coVerify(exactly = 1) { invoiceGateway.createInvoice(d) }
        coVerify(exactly = 1) { deliveryRepository.save(any()) }
    }

    @Test
    fun `should return 422 for IN_PROGRESS deliveries`() = runBlocking {
        val id = UUID.randomUUID()
        val d = Delivery.createNew(id = id, vehicleId = "v1", address = "a1", startedAt = Instant.now(), status = Status.IN_PROGRESS)

        coEvery { deliveryRepository.findById(id) } returns d

        val result = useCase.execute(id)

        assertEquals(422, result.status)
        assertEquals("Delivery not finished", result.error)
        coVerify(exactly = 0) { invoiceGateway.createInvoice(any()) }
    }

    @Test
    fun `should handle idempotency if already invoiced`() = runBlocking {
        val id = UUID.randomUUID()
        val d = Delivery.createNew(id = id, vehicleId = "v1", address = "a1", startedAt = Instant.now(), status = Status.DELIVERED, finishedAt = Instant.now(), invoiceId = "existing-inv")

        coEvery { deliveryRepository.findById(id) } returns d

        val result = useCase.execute(id)

        assertEquals(200, result.status)
        assertEquals("existing-inv", result.invoiceId)
        coVerify(exactly = 0) { invoiceGateway.createInvoice(any()) }
    }
}
