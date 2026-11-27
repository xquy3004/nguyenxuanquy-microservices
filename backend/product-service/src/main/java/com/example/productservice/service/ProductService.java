package com.example.productservice.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.productservice.dto.ProductResponse;
import com.example.productservice.entity.Brand;
import com.example.productservice.entity.Category;
import com.example.productservice.entity.Product;
import com.example.productservice.exception.ResourceNotFoundException;
import com.example.productservice.repository.BrandRepository;
import com.example.productservice.repository.CategoryRepository;
import com.example.productservice.repository.ProductImageRepository;
import com.example.productservice.repository.ProductRepository;

@Service
@Transactional
public class ProductService {

    private final ProductRepository repository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final ProductImageRepository imageRepository;

    public ProductService(ProductRepository repository, CategoryRepository categoryRepository,
                          BrandRepository brandRepository, ProductImageRepository imageRepository) {
        this.repository = repository;
        this.categoryRepository = categoryRepository;
        this.brandRepository = brandRepository;
        this.imageRepository = imageRepository;
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
            product.getId(),
            product.getName(),
            product.getPrice());
    }

    public List<ProductResponse> getAll() {
        return repository.findAll()
        .stream()
        .map(this::toResponse)
        .toList();
    }

    public ProductResponse getById(Long id) {
        Product product = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Không tìm thấy sản phẩm: " + id
                        )
                );
        return toResponse(product);
    }

    private Product findEntityById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm: " + id));
    }

    public Product create(Product input) {
        Product product = new Product();
        copyFields(product, input);
        return repository.save(product);
    }

    public Product update(Long id, Product input) {
        Product product = findEntityById(id);
        copyFields(product, input);
        return repository.save(product);
    }

    private void copyFields(Product product, Product input) {
        if (input.getCategory() == null || input.getCategory().getId() == null
                || input.getBrand() == null || input.getBrand().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category ID and brand ID are required");
        }
        Category category = categoryRepository.findById(input.getCategory().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"));
        Brand brand = brandRepository.findById(input.getBrand().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Brand not found"));
        product.setName(input.getName());
        product.setPrice(input.getPrice());
        product.setQuantity(input.getQuantity());
        product.setCategory(category);
        product.setBrand(brand);
    }

    public void delete(Long id) {
        Product product = findEntityById(id);
        if (imageRepository.existsByProductId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Product is referenced by an image");
        }
        repository.delete(product);
    }
}

