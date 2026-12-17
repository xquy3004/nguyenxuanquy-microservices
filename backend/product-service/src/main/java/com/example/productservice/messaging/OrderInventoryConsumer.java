package com.example.productservice.messaging;

import com.example.productservice.config.RabbitMQConfig;
import com.example.productservice.dto.OrderCreatedEvent;
import com.example.productservice.dto.OrderItemEvent;
import com.example.productservice.entity.ProcessedMessage;
import com.example.productservice.repository.ProcessedMessageRepository;
import com.example.productservice.service.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OrderInventoryConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderInventoryConsumer.class);

    private final ProductService productService;
    private final ProcessedMessageRepository processedMessageRepository;

    public OrderInventoryConsumer(
            ProductService productService,
            ProcessedMessageRepository processedMessageRepository) {
        this.productService = productService;
        this.processedMessageRepository = processedMessageRepository;
    }

    @RabbitListener(queues = RabbitMQConfig.INVENTORY_QUEUE)
    @Transactional
    public void handleOrderCreated(OrderCreatedEvent event) {
        if (event == null || event.orderId() == null || event.items() == null || event.items().isEmpty()) {
            log.warn("OrderInventoryConsumer - Invalid OrderCreatedEvent: {}", event);
            return;
        }

        String messageKey = "ORDER_CREATED:" + event.orderId();
        if (processedMessageRepository.existsByMessageKey(messageKey)) {
            log.warn("OrderInventoryConsumer - Duplicate message ignored: {}", messageKey);
            return;
        }

        log.info("OrderInventoryConsumer - Received OrderCreatedEvent: {} on thread {}",
                event, Thread.currentThread().getName());

        boolean anyProcessed = false;
        for (OrderItemEvent item : event.items()) {
            try {
                productService.deductInventory(item.productId(), item.quantity());
                anyProcessed = true;
            } catch (Exception ex) {
                log.error("OrderInventoryConsumer - Cannot deduct inventory for order #{}, product #{}: {}",
                        event.orderId(), item.productId(), ex.getMessage());
            }
        }

        if (anyProcessed) {
            processedMessageRepository.save(new ProcessedMessage(messageKey));
        }
    }

    @RabbitListener(queues = RabbitMQConfig.INVENTORY_RESTORE_QUEUE)
    @Transactional
    public void handleOrderCancelled(OrderCreatedEvent event) {
        if (event == null || event.orderId() == null || event.items() == null || event.items().isEmpty()) {
            log.warn("OrderInventoryConsumer - Invalid OrderCancelledEvent: {}", event);
            return;
        }

        String messageKey = "ORDER_CANCELLED:" + event.orderId();
        if (processedMessageRepository.existsByMessageKey(messageKey)) {
            log.warn("OrderInventoryConsumer - Duplicate cancel message ignored: {}", messageKey);
            return;
        }

        log.info("OrderInventoryConsumer - Received OrderCancelledEvent: {} on thread {}",
                event, Thread.currentThread().getName());

        boolean anyProcessed = false;
        for (OrderItemEvent item : event.items()) {
            try {
                productService.restoreInventory(item.productId(), item.quantity());
                anyProcessed = true;
            } catch (Exception ex) {
                log.error("OrderInventoryConsumer - Cannot restore inventory for order #{}, product #{}: {}",
                        event.orderId(), item.productId(), ex.getMessage());
            }
        }

        if (anyProcessed) {
            processedMessageRepository.save(new ProcessedMessage(messageKey));
        }
    }
}
