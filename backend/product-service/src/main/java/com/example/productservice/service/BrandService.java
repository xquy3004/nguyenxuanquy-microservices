package com.example.productservice.service;

import com.example.productservice.dto.BrandRequest;
import com.example.productservice.dto.BrandResponse;
import com.example.productservice.entity.Brand;
import com.example.productservice.exception.ResourceNotFoundException;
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

    private BrandResponse toResponse(Brand brand) {
        return new BrandResponse(
                brand.getId(),
                brand.getName(),
                brand.getDescription()
        );
    }

    private Brand findEntityById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thương hiệu: " + id));
    }

    public List<BrandResponse> getAll() {
        return repository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public BrandResponse getById(Long id) {
        return toResponse(findEntityById(id));
    }

    public BrandResponse create(BrandRequest request) {
        Brand brand = new Brand();
        brand.setName(request.name());
        brand.setDescription(request.description());
        return toResponse(repository.save(brand));
    }

    public BrandResponse update(Long id, BrandRequest request) {
        Brand brand = findEntityById(id);
        brand.setName(request.name());
        brand.setDescription(request.description());
        return toResponse(repository.save(brand));
    }

    public void delete(Long id) {
        Brand brand = findEntityById(id);
        if (productRepository.existsByBrandId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Không thể xóa thương hiệu đang có sản phẩm thuộc về");
        }
        repository.delete(brand);
    }
}
