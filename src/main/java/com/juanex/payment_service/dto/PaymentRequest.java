package com.juanex.payment_service.dto;

import java.math.BigDecimal;

public record PaymentRequest(Long customerId, BigDecimal amount) {
}
