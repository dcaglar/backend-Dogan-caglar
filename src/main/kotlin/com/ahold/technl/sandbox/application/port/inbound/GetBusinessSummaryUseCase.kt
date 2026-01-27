package com.ahold.technl.sandbox.application.port.inbound

import com.ahold.technl.sandbox.application.command.BusinessSummary

interface GetBusinessSummaryUseCase {
    suspend fun execute(): BusinessSummary
}
