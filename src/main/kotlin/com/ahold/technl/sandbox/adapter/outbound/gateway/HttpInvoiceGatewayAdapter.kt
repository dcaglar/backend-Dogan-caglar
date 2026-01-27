package com.ahold.technl.sandbox.adapter.outbound.gateway

import com.ahold.technl.sandbox.domain.model.Delivery
import com.ahold.technl.sandbox.domain.port.InvoiceGateway
import kotlinx.coroutines.reactor.awaitSingle
import java.time.Duration
import java.time.Instant
import java.util.UUID
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient

@Component
class HttpInvoiceGatewayAdapter(
        @Value("\${invoice-service.url}") private val invoiceServiceUrl: String,
        private val webClient: WebClient
) : InvoiceGateway {

        // Global semaphore for API access to respect vendor limits
        private val apiSemaphore = Semaphore(50)

        data class InvoiceRequest(
                val deliveryId: UUID,
                val vehicleId: String,
                val address: String,
                val deliveredAt: Instant
        )

        data class InvoiceResponse(val id: String)

        override suspend fun createInvoice(delivery: Delivery): String? =
                apiSemaphore.withPermit {
                        val request =
                                InvoiceRequest(
                                        deliveryId = delivery.id,
                                        vehicleId = delivery.vehicleId,
                                        address = delivery.address,
                                        deliveredAt = delivery.finishedAt ?: Instant.now()
                                )

                        return@withPermit try {
                                // Using Coroutine support for WebClient
                                val response =
                                        webClient
                                                .post()
                                                .uri("$invoiceServiceUrl/v1/invoices")
                                                .bodyValue(request)
                                                .retrieve()
                                                .bodyToMono(InvoiceResponse::class.java)
                                                .timeout(Duration.ofSeconds(10))
                                                .awaitSingle()

                                response.id
                        } catch (e: Exception) {
                                // In a real app we might log the error here
                                null
                        }
                }
}
