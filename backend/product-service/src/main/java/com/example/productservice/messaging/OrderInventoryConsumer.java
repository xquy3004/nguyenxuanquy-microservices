package com.example.productservice.messaging;

import com.example.productservice.config.RabbitMQConfig;
import com.example.productservice.dto.OrderCreatedEvent;
import com.example.productservice.dto.OrderItemEvent;
import com.example.productservice.service.ProductService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class OrderInventoryConsumer {

    private final ProductService productService;

    public OrderInventoryConsumer(ProductService productService) {
        this.productService = productService;
    }

    @RabbitListener(queues = RabbitMQConfig.INVENTORY_QUEUE)
    public void handleOrderCreated(OrderCreatedEvent event) {
        System.out.println("OrderInventoryConsumer - Nhận sự kiện đơn hàng: " + event);
        System.out.println("Consumer Thread: " + Thread.currentThread().getName());

        if (event == null || event.orderId() == null || event.items() == null || event.items().isEmpty()) {
            System.err.println("OrderInventoryConsumer - Lỗi: Message không hợp lệ (thiếu orderId hoặc danh sách items rỗng)");
            return;
        }

        for (OrderItemEvent item : event.items()) {
            if (item == null || item.productId() == null || item.productId() <= 0
                    || item.quantity() == null || item.quantity() <= 0) {
                System.err.println("OrderInventoryConsumer - Lỗi dữ liệu item không hợp lệ trong đơn #"
                        + event.orderId() + ": " + item);
                continue;
            }

            try {
                productService.deductInventory(item.productId(), item.quantity());
            } catch (Exception ex) {
                System.err.println("OrderInventoryConsumer - Không thể cập nhật tồn kho cho đơn #"
                        + event.orderId() + ", sản phẩm #" + item.productId() + ": " + ex.getMessage());
            }
        }
    }
}
