package com.example.productservice.service;

import com.example.productservice.entity.Product;
import com.example.productservice.entity.ProductImage;
import com.example.productservice.repository.ProductImageRepository;
import com.example.productservice.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
@Transactional
public class ProductImageService {

    private final ProductImageRepository repository;
    private final ProductRepository productRepository;

    public ProductImageService(ProductImageRepository repository, ProductRepository productRepository) {
        this.repository = repository;
        this.productRepository = productRepository;
    }

    public List<ProductImage> getAll() {
        return repository.findAll();
    }

    public ProductImage getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product image not found"));
    }

    public ProductImage create(ProductImage input) {
        ProductImage image = new ProductImage();
        copyFields(image, input);
        return repository.save(image);
    }

    public ProductImage update(Long id, ProductImage input) {
        ProductImage image = getById(id);
        copyFields(image, input);
        return repository.save(image);
    }

    private void copyFields(ProductImage image, ProductImage input) {
        if (input.getProduct() == null || input.getProduct().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product ID is required");
        }
        Product product = productRepository.findById(input.getProduct().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        image.setProduct(product);
        image.setImageUrl(input.getImageUrl());
    }

    public void delete(Long id) {
        repository.delete(getById(id));
    }
}

