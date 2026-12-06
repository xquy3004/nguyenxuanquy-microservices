package com.example.orderservice.service;

import com.example.orderservice.client.ProductClient;
import com.example.orderservice.dto.OrderCreatedEvent;
import com.example.orderservice.dto.OrderItemEvent;
import com.example.orderservice.dto.OrderItemRequest;
import com.example.orderservice.dto.OrderItemResponse;
import com.example.orderservice.dto.OrderRequest;
import com.example.orderservice.dto.OrderResponse;
import com.example.orderservice.dto.OrderUpdateRequest;
import com.example.orderservice.dto.ProductResponse;
import com.example.orderservice.entity.Order;
import com.example.orderservice.entity.OrderItem;
import com.example.orderservice.exception.ResourceNotFoundException;
import com.example.orderservice.messaging.OrderEventProducer;
import com.example.orderservice.repository.OrderItemRepository;
import com.example.orderservice.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class OrderService {

    private final OrderRepository repository;
    private final OrderItemRepository itemRepository;
    private final ProductClient productClient;
    private final OrderEventProducer orderEventProducer;

    public OrderService(
            OrderRepository repository,
            OrderItemRepository itemRepository,
            ProductClient productClient,
            OrderEventProducer orderEventProducer) {
        this.repository = repository;
        this.itemRepository = itemRepository;
        this.productClient = productClient;
        this.orderEventProducer = orderEventProducer;
    }

    public ProductResponse getProduct(Long productId) {
        return productClient.getById(productId);
    }

    private OrderItemResponse toItemResponse(OrderItem item) {
        return new OrderItemResponse(
                item.getId(),
                item.getProductId(),
                item.getQuantity(),
                item.getUnitPrice()
        );
    }

    private OrderResponse toResponse(Order order, List<OrderItem> items) {
        List<OrderItemResponse> itemResponses = items.stream()
                .map(this::toItemResponse)
                .toList();
        return new OrderResponse(
                order.getId(),
                order.getCustomerId(),
                order.getStatus(),
                order.getTotalAmount(),
                itemResponses
        );
    }

    private Order findEntityById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng: " + id));
    }

    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        BigDecimal totalAmount = BigDecimal.ZERO;

        Order order = new Order();
        order.setCustomerId(1L);
        order.setStatus("PENDING");
        order.setTotalAmount(BigDecimal.ZERO);

        List<OrderItem> orderItems = new ArrayList<>();

        for (OrderItemRequest item : request.items()) {
            ProductResponse product = productClient.getById(item.productId());
            if (product == null || product.price() == null) {
                throw new ResourceNotFoundException("Không tìm thấy sản phẩm: " + item.productId());
            }

            BigDecimal amount = product.price()
                    .multiply(BigDecimal.valueOf(item.quantity()));
            totalAmount = totalAmount.add(amount);

            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(product.id());
            orderItem.setQuantity(item.quantity());
            orderItem.setUnitPrice(product.price());
            orderItems.add(orderItem);
        }

        order.setTotalAmount(totalAmount);

        Order savedOrder = repository.save(order);
        for (OrderItem orderItem : orderItems) {
            orderItem.setOrder(savedOrder);
        }
        List<OrderItem> savedItems = itemRepository.saveAll(orderItems);

        // Gửi sự kiện bất đồng bộ qua RabbitMQ để Product Service cập nhật tồn kho
        List<OrderItemEvent> itemEvents = savedItems.stream()
                .map(oi -> new OrderItemEvent(oi.getProductId(), oi.getQuantity()))
                .toList();
        orderEventProducer.sendOrderCreatedEvent(
                new OrderCreatedEvent(savedOrder.getId(), itemEvents)
        );

        return toResponse(savedOrder, savedItems);
    }

    public List<OrderResponse> getAll() {
        return repository.findAll().stream()
                .map(order -> toResponse(order, itemRepository.findByOrderId(order.getId())))
                .toList();
    }

    public OrderResponse getById(Long id) {
        Order order = findEntityById(id);
        return toResponse(order, itemRepository.findByOrderId(order.getId()));
    }

    public OrderResponse updateStatus(Long id, OrderUpdateRequest request) {
        Order order = findEntityById(id);
        order.setStatus(request.status());
        Order saved = repository.save(order);
        return toResponse(saved, itemRepository.findByOrderId(saved.getId()));
    }

    public void delete(Long id) {
        Order order = findEntityById(id);
        itemRepository.deleteByOrderId(id);
        repository.delete(order);
    }
}
