package com.ahold.technl.sandbox.application.service

import com.ahold.technl.sandbox.application.command.BusinessSummary
import com.ahold.technl.sandbox.application.port.inbound.GetBusinessSummaryUseCase
import com.ahold.technl.sandbox.domain.port.DeliveryRepository
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit

class GetBusinessSummaryService(private val repository: DeliveryRepository) :
        GetBusinessSummaryUseCase {

        override suspend fun execute(): BusinessSummary {
                val amsterdamZone = ZoneId.of("Europe/Amsterdam")
                val now = ZonedDateTime.now(amsterdamZone)

                // Match the 'yesterday' logic expected by yesterday logic expected by
                // verify_summary.sh
                val startOfYesterday =
                        now.minusDays(1).toLocalDate().atStartOfDay(amsterdamZone).toInstant()
                val endOfYesterday = now.toLocalDate().atStartOfDay(amsterdamZone).toInstant()

                val stats = repository.findStatsBetween(startOfYesterday, endOfYesterday)

                val avgMinutes =
                        if (stats.totalCount > 1 &&
                                        stats.firstDeliveryAt != null &&
                                        stats.lastDeliveryAt != null
                        ) {
                                val durationMinutes =
                                        ChronoUnit.MINUTES
                                                .between(
                                                        stats.firstDeliveryAt,
                                                        stats.lastDeliveryAt
                                                )
                                                .toDouble()
                                durationMinutes / (stats.totalCount - 1)
                        } else {
                                0.0
                        }

                return BusinessSummary(
                        deliveries = stats.totalCount,
                        averageMinutesBetweenDeliveryStart = avgMinutes
                )
        }
}
