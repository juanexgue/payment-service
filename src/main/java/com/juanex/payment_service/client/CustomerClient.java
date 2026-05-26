package com.juanex.payment_service.client;

import com.juanex.payment_service.dto.CustomerResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
public class CustomerClient {
    private final RestTemplate restTemplate;

    @CircuitBreaker(
            name = "customerService",
            fallbackMethod = "fallbackCustomer"
    )
    public CustomerResponse getCustomerById(Long customerId) {

        return restTemplate.getForObject(
                "http://localhost:8081/api/customers/" + customerId,
                CustomerResponse.class
        );
    }

    public CustomerResponse fallbackCustomer(
            Long customerId,
            Throwable throwable
    ) {
        return new CustomerResponse(
                customerId,
                "Cliente no disponible",
                "no-disponible@system.com"
        );
    }

}
