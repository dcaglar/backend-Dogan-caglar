package com.ahold.technl.sandbox.adapter.inbound.rest

import com.ahold.technl.sandbox.application.command.BusinessSummary
import com.ahold.technl.sandbox.application.command.DeliveryResult
import com.ahold.technl.sandbox.application.service.DeliveryOrchestrator
import com.ahold.technl.sandbox.domain.model.Delivery
import com.ahold.technl.sandbox.domain.model.Status
import io.mockk.coEvery
import io.mockk.mockk
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.http.MediaType
import org.springframework.test.web.reactive.server.WebTestClient
import java.time.Instant
import java.util.*

@WebFluxTest(DeliveryController::class)
class DeliveryControllerTest {

    @Autowired
    private lateinit var webTestClient: WebTestClient

    @Autowired
    private lateinit var orchestrator: DeliveryOrchestrator

    @TestConfiguration
    class TestConfig {
        @Bean
        fun orchestrator() = mockk<DeliveryOrchestrator>()
    }

    @Test
    fun `should create delivery successfully`() {
        val id = UUID.randomUUID()
        val startedAt = Instant.parse("2023-10-09T10:00:00Z")
        val request = DeliveryRequestDto(
            vehicleId = "VEH-1",
            address = "Street 1",
            status = Status.IN_PROGRESS,
            startedAt = startedAt,
            id = id
        )
        val delivery = Delivery.createNew(
            id = id,
            vehicleId = "VEH-1",
            address = "Street 1",
            status = Status.IN_PROGRESS,
            startedAt = startedAt
        )
        val result = DeliveryResult.Created(delivery)

        coEvery { orchestrator.createDelivery(any()) } returns result

        webTestClient.post()
            .uri("/deliveries")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .exchange()
            .expectStatus().isCreated
            .expectBody()
            .jsonPath("$.id").isEqualTo(id.toString())
            .jsonPath("$.vehicleId").isEqualTo("VEH-1")
            .jsonPath("$.address").isEqualTo("Street 1")
    }

    @Test
    fun `should return existing delivery successfully`() {
        val id = UUID.randomUUID()
        val startedAt = Instant.parse("2023-10-09T10:00:00Z")
        val request = DeliveryRequestDto(
            vehicleId = "VEH-1",
            address = "Street 1",
            status = Status.IN_PROGRESS,
            startedAt = startedAt,
            id = id
        )
        val delivery = Delivery.createNew(
            id = id,
            vehicleId = "VEH-1",
            address = "Street 1",
            status = Status.IN_PROGRESS,
            startedAt = startedAt
        )
        val result = DeliveryResult.Existing(delivery)

        coEvery { orchestrator.createDelivery(any()) } returns result

        webTestClient.post()
            .uri("/deliveries")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .exchange()
            .expectStatus().isOk
            .expectBody()
            .jsonPath("$.id").isEqualTo(id.toString())
    }

    @Test
    fun `should return business summary`() {
        val summary = BusinessSummary(
            deliveries = 10L,
            averageMinutesBetweenDeliveryStart = 45.5
        )
        coEvery { orchestrator.getBusinessSummary() } returns summary

        webTestClient.get()
            .uri("/deliveries/business-summary")
            .exchange()
            .expectStatus().isOk
            .expectBody()
            .jsonPath("$.deliveries").isEqualTo(10)
            .jsonPath("$.averageMinutesBetweenDeliveryStart").isEqualTo(45.5)
    }

    @Test
    fun `should return 400 when validation fails`() {
        val request = mapOf(
            "vehicleId" to "", // Blank vehicleId
            "address" to "Address",
            "startedAt" to "2023-10-09T10:00:00Z"
        )

        webTestClient.post()
            .uri("/deliveries")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .exchange()
            .expectStatus().isBadRequest
    }
}
