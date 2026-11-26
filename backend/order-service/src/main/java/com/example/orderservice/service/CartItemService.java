package com.example.orderservice.service;

import com.example.orderservice.entity.CartItem;
import com.example.orderservice.repository.CartItemRepository;
import com.example.orderservice.entity.Cart;
import com.example.orderservice.repository.CartRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
@Transactional
public class CartItemService {

    private final CartItemRepository repository;
    private final CartRepository parentRepository;

    public CartItemService(CartItemRepository repository, CartRepository parentRepository) {
        this.repository = repository;
        this.parentRepository = parentRepository;
    }

    public List<CartItem> getAll() {
        return repository.findAll();
    }

    public CartItem getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "CartItem not found"));
    }

    public CartItem create(CartItem input) {
        CartItem cartItem = new CartItem();
        copyFields(cartItem, input);
        return repository.save(cartItem);
    }

    public CartItem update(Long id, CartItem input) {
        CartItem cartItem = getById(id);
        copyFields(cartItem, input);
        return repository.save(cartItem);
    }

    private void copyFields(CartItem target, CartItem input) {
        if (input.getCart() == null || input.getCart().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cart ID is required");
        }
        Cart cart = parentRepository.findById(input.getCart().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart not found"));
        target.setCart(cart);
        target.setProductId(input.getProductId());
        target.setQuantity(input.getQuantity());
    }

    public void delete(Long id) {
        repository.delete(getById(id));
    }
}

