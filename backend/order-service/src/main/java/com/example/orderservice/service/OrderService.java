package com.example.orderservice.service;

import com.example.orderservice.client.ProductClient;
import com.example.orderservice.dto.OrderItemRequest;
import com.example.orderservice.dto.OrderRequest;
import com.example.orderservice.dto.OrderResponse;
import com.example.orderservice.dto.ProductResponse;
import com.example.orderservice.entity.Order;
import com.example.orderservice.entity.OrderItem;
import com.example.orderservice.exception.ResourceNotFoundException;
import com.example.orderservice.repository.OrderRepository;
import com.example.orderservice.repository.OrderItemRepository;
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

    private final OrderRepository repository;
    private final OrderItemRepository itemRepository;
    private final ProductClient productClient;

    public OrderService(
            OrderRepository repository,
            OrderItemRepository itemRepository,
            ProductClient productClient) {
        this.repository = repository;
        this.itemRepository = itemRepository;
        this.productClient = productClient;
    }

    public ProductResponse getProduct(Long productId) {
        return productClient.getById(productId);
    }

    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        BigDecimal totalAmount = BigDecimal.ZERO;

        Order order = new Order();
        order.setCustomerId(1L);
        order.setStatus("PENDING");

        List<OrderItem> orderItems = new ArrayList<>();

        for (OrderItemRequest item : request.items()) {
            // Gọi Product Service
            ProductResponse product = productClient.getById(item.productId());
            if (product == null || product.price() == null) {
                throw new ResourceNotFoundException("Không tìm thấy sản phẩm: " + item.productId());
            }

            // Tính thành tiền
            BigDecimal amount = product.price()
                    .multiply(BigDecimal.valueOf(item.quantity()));

            // Tính tổng tiền đơn hàng
            totalAmount = totalAmount.add(amount);

            // Tạo OrderItem tương ứng
            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(product.id());
            orderItem.setQuantity(item.quantity());
            orderItem.setUnitPrice(product.price());
            orderItems.add(orderItem);
        }

        // Cập nhật tổng tiền đơn hàng
        order.setTotalAmount(totalAmount);

        // Lưu Order và OrderItem
        Order savedOrder = repository.save(order);
        for (OrderItem orderItem : orderItems) {
            orderItem.setOrder(savedOrder);
        }
        itemRepository.saveAll(orderItems);

        // Chuyển đổi Entity sang OrderResponse và trả về kết quả
        return new OrderResponse(savedOrder.getId(), savedOrder.getTotalAmount());
    }

    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        BigDecimal totalAmount = BigDecimal.ZERO;

        // Khởi tạo đơn hàng
        Order order = new Order();
        order.setCustomerId(1L);
        order.setStatus("PENDING");
        order.setTotalAmount(BigDecimal.ZERO);

        List<OrderItem> orderItems = new ArrayList<>();

        for (OrderItemRequest item : request.items()) {
            // Gọi Product Service
            ProductResponse product = productClient.getById(item.productId());

            if (product == null || product.price() == null) {
                throw new ResourceNotFoundException("Không tìm thấy sản phẩm: " + item.productId());
            }

            // Tính thành tiền
            BigDecimal amount = product.price()
                    .multiply(BigDecimal.valueOf(item.quantity()));

            // Tính tổng tiền đơn hàng
            totalAmount = totalAmount.add(amount);

            // Tạo OrderItem tương ứng
            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(product.id());
            orderItem.setQuantity(item.quantity());
            orderItem.setUnitPrice(product.price());
            orderItems.add(orderItem);
        }

        // Cập nhật tổng tiền đơn hàng
        order.setTotalAmount(totalAmount);

        // Lưu Order và OrderItem
        Order savedOrder = repository.save(order);
        for (OrderItem orderItem : orderItems) {
            orderItem.setOrder(savedOrder);
        }
        itemRepository.saveAll(orderItems);

        // Chuyển đổi Entity sang OrderResponse và trả về kết quả
        return new OrderResponse(savedOrder.getId(), savedOrder.getTotalAmount());
    }

    public List<Order> getAll() {
        return repository.findAll();
    }

    public Order getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
    }

    public Order create(Order input) {
        Order order = new Order();
        copyFields(order, input);
        return repository.save(order);
    }

    public Order update(Long id, Order input) {
        Order order = getById(id);
        copyFields(order, input);
        return repository.save(order);
    }

    private void copyFields(Order target, Order input) {
        target.setCustomerId(input.getCustomerId());
        target.setStatus(input.getStatus());
        target.setTotalAmount(input.getTotalAmount());
    }

    public void delete(Long id) {
        Order order = getById(id);
        if (itemRepository.existsByOrderId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Order is referenced by an item");
        }
        repository.delete(order);
    }
}

