package com.ahold.technl.sandbox.application.service

import com.ahold.technl.sandbox.domain.port.DeliveryRepository
import com.ahold.technl.sandbox.domain.model.DeliveryStats
import io.mockk.coEvery
import io.mockk.mockk
import java.time.Instant
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class GetBusinessSummaryServiceTest {

    private val repository = mockk<DeliveryRepository>()
    private val useCase = GetBusinessSummaryService(repository)

    @Test
    fun `should calculate average correctly`() = runBlocking {
        val start = Instant.parse("2023-10-09T00:00:00Z")
        val end = Instant.parse("2023-10-09T23:59:59Z")

        val stats =
                DeliveryStats(
                        totalCount = 3,
                        firstDeliveryAt = Instant.parse("2023-10-09T10:00:00Z"),
                        lastDeliveryAt = Instant.parse("2023-10-09T14:00:00Z")
                )

        coEvery { repository.findStatsBetween(any(), any()) } returns stats

        val result = useCase.execute()

        assertEquals(3, result.deliveries)
        // 4 hours (240 mins) / 2 gaps = 120 mins
        assertEquals(120.0, result.averageMinutesBetweenDeliveryStart)
    }
}
