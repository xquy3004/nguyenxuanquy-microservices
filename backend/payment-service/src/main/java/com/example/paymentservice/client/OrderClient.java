package com.example.paymentservice.client;

import com.example.paymentservice.dto.OrderResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class OrderClient {

    private final RestClient restClient;

    public OrderClient(
            RestClient.Builder builder,
            @Value("${services.order.url}") String url
    ) {
        this.restClient = builder
                .baseUrl(url)
                .build();
    }

    public OrderResponse getById(Long id) {
        return restClient.get()
                .uri("/api/orders/{id}", id)
                .retrieve()
                .body(OrderResponse.class);
    }
}
