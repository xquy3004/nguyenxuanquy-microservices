package com.example.orderservice.messaging;

import com.example.orderservice.config.RabbitMQConfig;
import com.example.orderservice.dto.PaymentCompletedEvent;
import com.example.orderservice.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(PaymentEventConsumer.class);
    private final OrderService orderService;

    public PaymentEventConsumer(OrderService orderService) {
        this.orderService = orderService;
    }

    @RabbitListener(queues = RabbitMQConfig.ORDER_PAYMENT_QUEUE)
    public void handlePaymentCompleted(PaymentCompletedEvent event) {
        if (event == null || event.orderId() == null) {
            log.warn("PaymentEventConsumer - Received invalid payment event: {}", event);
            return;
        }
        log.info("PaymentEventConsumer - Received PaymentCompletedEvent for order #{} (payment #{})",
                event.orderId(), event.paymentId());
        try {
            orderService.markOrderPaid(event.orderId());
        } catch (Exception ex) {
            log.error("PaymentEventConsumer - Failed to update order #{}: {}", event.orderId(), ex.getMessage());
        }
    }
}
