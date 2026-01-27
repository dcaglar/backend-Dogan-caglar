package com.ahold.technl.sandbox.adapter.inbound.rest

import com.ahold.technl.sandbox.application.command.CreateDeliveryCommand
import com.ahold.technl.sandbox.application.command.DeliveryResult
import com.ahold.technl.sandbox.application.service.DeliveryOrchestrator
import com.ahold.technl.sandbox.application.command.BusinessSummary
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/deliveries")
class DeliveryController(private val orchestrator: DeliveryOrchestrator) {

    @PostMapping
    suspend fun createDelivery(
            @Valid @RequestBody request: DeliveryRequestDto
    ): ResponseEntity<DeliveryResponseDto> {
        val command =
                CreateDeliveryCommand(
                        vehicleId = request.vehicleId,
                        address = request.address,
                        status = request.status,
                        startedAt = request.startedAt,
                        finishedAt = request.finishedAt,
                        id = request.id
                )
        val result = orchestrator.createDelivery(command)

        return when (result) {
            is DeliveryResult.Created ->
                    ResponseEntity.status(HttpStatus.CREATED)
                            .body(DeliveryResponseDto.fromDomain(result.delivery))
            is DeliveryResult.Updated ->
                    ResponseEntity.ok(DeliveryResponseDto.fromDomain(result.delivery))
            is DeliveryResult.Existing ->
                    ResponseEntity.ok(DeliveryResponseDto.fromDomain(result.delivery))
        }
    }



    @PostMapping("/invoice")
    suspend fun createInvoice(
        @Valid @RequestBody request: CreateInvoiceRequestDto
    ): ResponseEntity<List<CreateInvoiceResultDto>> {
        // Orchestrator handles technical parallelization of the individual IDs
        val results = orchestrator.createInvoices(request.deliveryIds)
        return ResponseEntity.status(207)
            .body(
                results.map {
                    CreateInvoiceResultDto(
                        deliveryId = it.deliveryId,
                        status = it.status,
                        invoiceId = it.invoiceId,
                        error = it.error
                    )
                }
            )
    }


    @GetMapping("/business-summary")
    suspend fun getBusinessSummary(): ResponseEntity<BusinessSummary> {
        return ResponseEntity.ok(orchestrator.getBusinessSummary() )
    }
}
