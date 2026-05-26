package com.juanex.payment_service.service.impl;

import com.juanex.payment_service.client.CustomerClient;
import com.juanex.payment_service.dto.PaymentRequest;
import com.juanex.payment_service.dto.PaymentResponse;
import com.juanex.payment_service.entity.Payment;
import com.juanex.payment_service.event.PaymentCreatedEvent;
import com.juanex.payment_service.repository.PaymentRepository;
import com.juanex.payment_service.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private static final String TOPIC = "payment-created-topic";

    private final PaymentRepository repository;
    private final KafkaTemplate<String, PaymentCreatedEvent> kafkaTemplate;
    private final CustomerClient customerClient;

    @Override
    public PaymentResponse create(PaymentRequest request) {

        customerClient.getCustomerById(request.customerId());

        Payment payment = Payment.builder()
                .customerId(request.customerId())
                .amount(request.amount())
                .status("APPROVED")
                .createdAt(LocalDateTime.now())
                .build();

        Payment saved = repository.save(payment);

        PaymentCreatedEvent event = new PaymentCreatedEvent(
                saved.getId(),
                saved.getCustomerId(),
                saved.getAmount(),
                saved.getStatus(),
                saved.getCreatedAt()
        );

        kafkaTemplate.send(TOPIC, event);

        return toResponse(saved);
    }

    @Override
    public List<PaymentResponse> findAll() {
        return repository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private PaymentResponse toResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getCustomerId(),
                payment.getAmount(),
                payment.getStatus(),
                payment.getCreatedAt()
        );
    }
}
