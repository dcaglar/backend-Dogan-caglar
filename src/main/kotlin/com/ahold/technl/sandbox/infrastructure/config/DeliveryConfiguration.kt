package com.ahold.technl.sandbox.infrastructure.config

import com.ahold.technl.sandbox.application.port.inbound.CreateDeliveryUseCase
import com.ahold.technl.sandbox.application.port.inbound.CreateInvoiceUseCase
import com.ahold.technl.sandbox.application.port.inbound.GetBusinessSummaryUseCase
import com.ahold.technl.sandbox.application.service.CreateDeliveryService
import com.ahold.technl.sandbox.application.service.CreateInvoiceService
import com.ahold.technl.sandbox.application.service.DeliveryOrchestrator
import com.ahold.technl.sandbox.application.service.GetBusinessSummaryService
import com.ahold.technl.sandbox.domain.port.DeliveryRepository
import com.ahold.technl.sandbox.domain.port.InvoiceGateway
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.reactive.function.client.WebClient
import java.time.ZoneId

@Configuration
class DeliveryConfiguration {

    @Bean
    fun createDeliveryUseCase(
            deliveryRepository: DeliveryRepository
    ): CreateDeliveryUseCase = CreateDeliveryService(deliveryRepository)

    @Bean
    fun getBusinessSummaryUseCase(
            deliveryRepository: DeliveryRepository
    ): GetBusinessSummaryUseCase = GetBusinessSummaryService(deliveryRepository)

    @Bean
    fun createInvoiceUseCase(
        deliveryRepository: DeliveryRepository,
        invoiceGateway: InvoiceGateway
    ): CreateInvoiceUseCase = CreateInvoiceService(deliveryRepository, invoiceGateway)

    @Bean
    fun deliveryOrchestrator(
        createDeliveryUseCase: CreateDeliveryUseCase,
        createInvoiceUseCase: CreateInvoiceUseCase,
        getBusinessSummaryUseCase: GetBusinessSummaryUseCase
    ): DeliveryOrchestrator {
        return DeliveryOrchestrator(
            createDeliveryUseCase,
            createInvoiceUseCase,
            getBusinessSummaryUseCase
        )
    }

    @Bean fun webClient(): WebClient = WebClient.builder().build()

    @Bean fun amsterdamZone(): ZoneId = ZoneId.of("Europe/Amsterdam")
}
