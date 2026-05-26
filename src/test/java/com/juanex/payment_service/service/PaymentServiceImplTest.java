package com.juanex.payment_service.service;

import com.juanex.payment_service.dto.PaymentRequest;
import com.juanex.payment_service.dto.PaymentResponse;
import com.juanex.payment_service.entity.Payment;
import com.juanex.payment_service.event.PaymentCreatedEvent;
import com.juanex.payment_service.repository.PaymentRepository;
import com.juanex.payment_service.service.impl.PaymentServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PaymentServiceImplTest {
    @Mock
    private PaymentRepository repository;

    @Mock
    private KafkaTemplate<String, PaymentCreatedEvent> kafkaTemplate;

    @InjectMocks
    private PaymentServiceImpl service;

    @Test
    void create_WhenPaymentRequestIsValid_ShouldSavePaymentAndPublishEvent() {
        // Arrange
        PaymentRequest request = new PaymentRequest(
                1L,
                BigDecimal.valueOf(150.50)
        );

        Payment savedPayment = Payment.builder()
                .id(10L)
                .customerId(1L)
                .amount(BigDecimal.valueOf(150.50))
                .status("APPROVED")
                .createdAt(LocalDateTime.now())
                .build();

        when(repository.save(any(Payment.class)))
                .thenReturn(savedPayment);

        // Act
        PaymentResponse response = service.create(request);

        // Assert
        assertNotNull(response);
        assertEquals(10L, response.id());
        assertEquals(1L, response.customerId());
        assertEquals(BigDecimal.valueOf(150.50), response.amount());
        assertEquals("APPROVED", response.status());

        verify(repository, times(1)).save(any(Payment.class));

        verify(kafkaTemplate, times(1))
                .send(eq("payment-created-topic"), any(PaymentCreatedEvent.class));
    }

    @Test
    void findAll_WhenPaymentsExist_ShouldReturnPaymentResponseList() {
        // Arrange
        Payment payment1 = Payment.builder()
                .id(1L)
                .customerId(1L)
                .amount(BigDecimal.valueOf(100))
                .status("APPROVED")
                .createdAt(LocalDateTime.now())
                .build();

        Payment payment2 = Payment.builder()
                .id(2L)
                .customerId(2L)
                .amount(BigDecimal.valueOf(200))
                .status("APPROVED")
                .createdAt(LocalDateTime.now())
                .build();

        when(repository.findAll())
                .thenReturn(List.of(payment1, payment2));

        // Act
        List<PaymentResponse> response = service.findAll();

        // Assert
        assertNotNull(response);
        assertEquals(2, response.size());
        assertEquals(1L, response.get(0).customerId());
        assertEquals(2L, response.get(1).customerId());

        verify(repository, times(1)).findAll();
    }
}
