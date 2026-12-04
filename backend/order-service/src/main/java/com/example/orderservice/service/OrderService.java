package com.example.orderservice.service;

import com.example.orderservice.client.ProductClient;
import com.example.orderservice.dto.ProductResponse;
import com.example.orderservice.entity.Order;
import com.example.orderservice.repository.OrderRepository;
import com.example.orderservice.repository.OrderItemRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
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

