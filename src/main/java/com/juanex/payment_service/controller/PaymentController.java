package com.juanex.payment_service.controller;

import com.juanex.payment_service.dto.PaymentRequest;
import com.juanex.payment_service.dto.PaymentResponse;
import com.juanex.payment_service.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentService service;

    @PostMapping
    public PaymentResponse create(@RequestBody PaymentRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<PaymentResponse> findAll() {
        return service.findAll();
    }
}
