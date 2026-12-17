package com.example.orderservice.service;

import com.example.orderservice.client.CustomerClient;
import com.example.orderservice.client.ProductClient;
import com.example.orderservice.dto.CustomerResponse;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository repository;
    private final OrderItemRepository itemRepository;
    private final ProductClient productClient;
    private final CustomerClient customerClient;
    private final OrderEventProducer orderEventProducer;

    public OrderService(
            OrderRepository repository,
            OrderItemRepository itemRepository,
            ProductClient productClient,
            CustomerClient customerClient,
            OrderEventProducer orderEventProducer) {
        this.repository = repository;
        this.itemRepository = itemRepository;
        this.productClient = productClient;
        this.customerClient = customerClient;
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
        Long customerId = request.customerId() != null ? request.customerId() : 1L;
        CustomerResponse customer = customerClient.getById(customerId);
        if (customer == null) {
            throw new ResourceNotFoundException("Không tìm thấy khách hàng: " + customerId);
        }

        BigDecimal totalAmount = BigDecimal.ZERO;

        Order order = new Order();
        order.setCustomerId(customer.id());
        order.setStatus("PENDING");
        order.setTotalAmount(BigDecimal.ZERO);

        List<OrderItem> orderItems = new ArrayList<>();

        for (OrderItemRequest item : request.items()) {
            ProductResponse product = productClient.getById(item.productId());
            if (product == null || product.price() == null) {
                throw new ResourceNotFoundException("Không tìm thấy sản phẩm: " + item.productId());
            }
            if (product.quantity() != null && product.quantity() < item.quantity()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Sản phẩm '" + product.name() + "' không đủ tồn kho (Hiện có: "
                                + product.quantity() + ", yêu cầu: " + item.quantity() + ")"
                );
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

        List<OrderItemEvent> itemEvents = savedItems.stream()
                .map(i -> new OrderItemEvent(i.getProductId(), i.getQuantity()))
                .toList();
        orderEventProducer.sendOrderCreatedEvent(new OrderCreatedEvent(savedOrder.getId(), itemEvents));

        return toResponse(savedOrder, savedItems);
    }

    public List<OrderResponse> getAll(String status) {
        String normalized = status != null ? status.trim() : "";
        return repository.findAll().stream()
                .filter(order -> normalized.isEmpty() || normalized.equalsIgnoreCase(order.getStatus()))
                .map(order -> toResponse(order, itemRepository.findByOrderId(order.getId())))
                .toList();
    }

    public OrderResponse getById(Long id) {
        Order order = findEntityById(id);
        return toResponse(order, itemRepository.findByOrderId(order.getId()));
    }

    public OrderResponse updateStatus(Long id, OrderUpdateRequest request) {
        Order order = findEntityById(id);
        if ("COMPLETED".equalsIgnoreCase(order.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Không thể chỉnh sửa đơn hàng đã hoàn tất");
        }
        if ("CANCELLED".equalsIgnoreCase(request.status())) {
            return cancelOrder(id);
        }
        order.setStatus(request.status());
        Order saved = repository.save(order);
        return toResponse(saved, itemRepository.findByOrderId(saved.getId()));
    }

    public OrderResponse cancelOrder(Long id) {
        Order order = findEntityById(id);
        if ("COMPLETED".equalsIgnoreCase(order.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Không thể hủy đơn hàng đã hoàn tất");
        }
        if ("CANCELLED".equalsIgnoreCase(order.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Đơn hàng #" + id + " đã được hủy trước đó");
        }

        order.setStatus("CANCELLED");
        Order saved = repository.save(order);
        List<OrderItem> items = itemRepository.findByOrderId(saved.getId());

        List<OrderItemEvent> itemEvents = items.stream()
                .map(i -> new OrderItemEvent(i.getProductId(), i.getQuantity()))
                .toList();
        orderEventProducer.sendOrderCancelledEvent(new OrderCreatedEvent(saved.getId(), itemEvents));

        return toResponse(saved, items);
    }

    public void markOrderPaid(Long orderId) {
        Order order = findEntityById(orderId);
        if ("CONFIRMED".equalsIgnoreCase(order.getStatus())
                || "COMPLETED".equalsIgnoreCase(order.getStatus())
                || "CANCELLED".equalsIgnoreCase(order.getStatus())) {
            log.info("Order #{} already in status {}, skipping duplicate payment event", orderId, order.getStatus());
            return;
        }
        order.setStatus("CONFIRMED");
        repository.save(order);
        log.info("Order #{} updated to CONFIRMED after payment completion", orderId);
    }

    public void delete(Long id) {
        Order order = findEntityById(id);
        if ("COMPLETED".equalsIgnoreCase(order.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Không thể xóa đơn hàng đã hoàn tất");
        }
        itemRepository.deleteByOrderId(id);
        repository.delete(order);
    }
}
