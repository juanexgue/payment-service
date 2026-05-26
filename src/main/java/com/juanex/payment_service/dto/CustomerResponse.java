package com.juanex.payment_service.dto;

public record CustomerResponse(
        Long id,
        String name,
        String email
) {
}
