package com.juanex.payment_service.service;

import com.juanex.payment_service.dto.PaymentRequest;
import com.juanex.payment_service.dto.PaymentResponse;
import java.util.List;

public interface PaymentService {
    PaymentResponse create(PaymentRequest request);

    List<PaymentResponse> findAll();
}
