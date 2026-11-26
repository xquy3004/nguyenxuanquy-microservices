package com.example.productservice.service;

import com.example.productservice.entity.Brand;
import com.example.productservice.repository.BrandRepository;
import com.example.productservice.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
@Transactional
public class BrandService {

    private final BrandRepository repository;
    private final ProductRepository productRepository;

    public BrandService(BrandRepository repository, ProductRepository productRepository) {
        this.repository = repository;
        this.productRepository = productRepository;
    }

    public List<Brand> getAll() {
        return repository.findAll();
    }

    public Brand getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Brand not found"));
    }

    public Brand create(Brand input) {
        Brand brand = new Brand();
        brand.setName(input.getName());
        brand.setDescription(input.getDescription());
        return repository.save(brand);
    }

    public Brand update(Long id, Brand input) {
        Brand brand = getById(id);
        brand.setName(input.getName());
        brand.setDescription(input.getDescription());
        return repository.save(brand);
    }

    public void delete(Long id) {
        Brand brand = getById(id);
        if (productRepository.existsByBrandId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Brand is referenced by a product");
        }
        repository.delete(brand);
    }
}

