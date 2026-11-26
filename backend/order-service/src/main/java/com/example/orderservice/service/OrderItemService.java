package com.example.orderservice.service;

import com.example.orderservice.entity.OrderItem;
import com.example.orderservice.repository.OrderItemRepository;
import com.example.orderservice.entity.Order;
import com.example.orderservice.repository.OrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
@Transactional
public class OrderItemService {

    private final OrderItemRepository repository;
    private final OrderRepository parentRepository;

    public OrderItemService(OrderItemRepository repository, OrderRepository parentRepository) {
        this.repository = repository;
        this.parentRepository = parentRepository;
    }

    public List<OrderItem> getAll() {
        return repository.findAll();
    }

    public OrderItem getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "OrderItem not found"));
    }

    public OrderItem create(OrderItem input) {
        OrderItem orderItem = new OrderItem();
        copyFields(orderItem, input);
        return repository.save(orderItem);
    }

    public OrderItem update(Long id, OrderItem input) {
        OrderItem orderItem = getById(id);
        copyFields(orderItem, input);
        return repository.save(orderItem);
    }

    private void copyFields(OrderItem target, OrderItem input) {
        if (input.getOrder() == null || input.getOrder().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Order ID is required");
        }
        Order order = parentRepository.findById(input.getOrder().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        target.setOrder(order);
        target.setProductId(input.getProductId());
        target.setQuantity(input.getQuantity());
        target.setUnitPrice(input.getUnitPrice());
    }

    public void delete(Long id) {
        repository.delete(getById(id));
    }
}

