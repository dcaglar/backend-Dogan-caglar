package com.ahold.technl.sandbox.application.command

import com.ahold.technl.sandbox.domain.model.Delivery

sealed class DeliveryResult {
    data class Created(val delivery: Delivery) : DeliveryResult()
    data class Updated(val delivery: Delivery) : DeliveryResult()
    data class Existing(val delivery: Delivery) : DeliveryResult()
}