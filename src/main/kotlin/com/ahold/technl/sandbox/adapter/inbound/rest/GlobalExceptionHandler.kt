package com.ahold.technl.sandbox.adapter.inbound.rest

import com.ahold.technl.sandbox.domain.exception.InvalidDeliveryStateException

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.server.ResponseStatusException
import java.time.Instant

@ControllerAdvice
class GlobalExceptionHandler {

    data class ErrorResponse(
        val timestamp: String,
        val status: Int,
        val message: String
    )

    @ExceptionHandler(ResponseStatusException::class)
    fun handleResponseStatusException(ex: ResponseStatusException): ResponseEntity<ErrorResponse> {
        return ResponseEntity(
            ErrorResponse(
                timestamp = Instant.now().toString(),
                status = ex.statusCode.value(),
                message = ex.reason ?: "An error occurred"
            ),
            ex.statusCode
        )
    }

    @ExceptionHandler(InvalidDeliveryStateException::class)
    fun handleInvalidDeliveryStateException(ex: InvalidDeliveryStateException): ResponseEntity<ErrorResponse> {
        return ResponseEntity(
            ErrorResponse(
                timestamp = Instant.now().toString(),
                status = HttpStatus.BAD_REQUEST.value(),
                message = ex.message ?: "Invalid delivery state"
            ),
            HttpStatus.BAD_REQUEST
        )
    }

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArgumentException(ex: IllegalArgumentException): ResponseEntity<ErrorResponse> {
        return ResponseEntity(
            ErrorResponse(
                timestamp = Instant.now().toString(),
                status = HttpStatus.BAD_REQUEST.value(),
                message = ex.message ?: "Invalid request"
            ),
            HttpStatus.BAD_REQUEST
        )
    }

    @ExceptionHandler(Exception::class)
    fun handleGeneralException(ex: Exception): ResponseEntity<ErrorResponse> {
        return ResponseEntity(
            ErrorResponse(
                timestamp = Instant.now().toString(),
                status = HttpStatus.INTERNAL_SERVER_ERROR.value(),
                message = "An unexpected error occurred: ${ex.message}"
            ),
            HttpStatus.INTERNAL_SERVER_ERROR
        )
    }
}
