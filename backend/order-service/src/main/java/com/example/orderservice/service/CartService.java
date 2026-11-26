package com.example.orderservice.service;

import com.example.orderservice.entity.Cart;
import com.example.orderservice.repository.CartRepository;
import com.example.orderservice.repository.CartItemRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
@Transactional
public class CartService {

    private final CartRepository repository;
    private final CartItemRepository itemRepository;

    public CartService(CartRepository repository, CartItemRepository itemRepository) {
        this.repository = repository;
        this.itemRepository = itemRepository;
    }

    public List<Cart> getAll() {
        return repository.findAll();
    }

    public Cart getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart not found"));
    }

    public Cart create(Cart input) {
        Cart cart = new Cart();
        copyFields(cart, input);
        return repository.save(cart);
    }

    public Cart update(Long id, Cart input) {
        Cart cart = getById(id);
        copyFields(cart, input);
        return repository.save(cart);
    }

    private void copyFields(Cart target, Cart input) {
        target.setCustomerId(input.getCustomerId());
    }

    public void delete(Long id) {
        Cart cart = getById(id);
        if (itemRepository.existsByCartId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cart is referenced by an item");
        }
        repository.delete(cart);
    }
}

