package com.example.productservice.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.productservice.dto.ProductRequest;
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
                product.getPrice(),
                product.getQuantity(),
                product.getCategory() != null ? product.getCategory().getId() : null,
                product.getCategory() != null ? product.getCategory().getName() : null,
                product.getBrand() != null ? product.getBrand().getId() : null,
                product.getBrand() != null ? product.getBrand().getName() : null
        );
    }

    public List<ProductResponse> getAll() {
        return repository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<ProductResponse> search(String keyword, Long categoryId, Long brandId) {
        String normalized = keyword != null ? keyword.trim().toLowerCase() : "";
        return repository.findAll()
                .stream()
                .filter(p -> normalized.isEmpty() || (p.getName() != null && p.getName().toLowerCase().contains(normalized)))
                .filter(p -> categoryId == null || (p.getCategory() != null && categoryId.equals(p.getCategory().getId())))
                .filter(p -> brandId == null || (p.getBrand() != null && brandId.equals(p.getBrand().getId())))
                .map(this::toResponse)
                .toList();
    }

    public ProductResponse getById(Long id) {
        Product product = findEntityById(id);
        return toResponse(product);
    }

    private Product findEntityById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm: " + id));
    }

    public ProductResponse create(ProductRequest request) {
        Product product = new Product();
        copyFields(product, request);
        return toResponse(repository.save(product));
    }

    public ProductResponse update(Long id, ProductRequest request) {
        Product product = findEntityById(id);
        copyFields(product, request);
        return toResponse(repository.save(product));
    }

    private void copyFields(Product product, ProductRequest request) {
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy loại sản phẩm: " + request.categoryId()));
        Brand brand = brandRepository.findById(request.brandId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thương hiệu: " + request.brandId()));
        product.setName(request.name());
        product.setPrice(request.price());
        product.setQuantity(request.quantity());
        product.setCategory(category);
        product.setBrand(brand);
    }

    public void delete(Long id) {
        Product product = findEntityById(id);
        if (imageRepository.existsByProductId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Không thể xóa sản phẩm đang có hình ảnh liên kết");
        }
        repository.delete(product);
    }

    public void deductInventory(Long productId, Integer quantity) {
        if (productId == null || productId <= 0) {
            throw new IllegalArgumentException("Mã sản phẩm không hợp lệ: " + productId);
        }
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Số lượng trừ tồn kho phải lớn hơn 0: " + quantity);
        }

        Product product = findEntityById(productId);
        int currentQty = product.getQuantity() != null ? product.getQuantity() : 0;
        if (currentQty < quantity) {
            throw new IllegalStateException(
                    "Không đủ tồn kho cho sản phẩm #" + productId
                            + " (Hiện có: " + currentQty + ", yêu cầu: " + quantity + ")"
            );
        }

        product.setQuantity(currentQty - quantity);
        repository.save(product);
        System.out.println(
                "ProductService - Đã trừ tồn kho sản phẩm #" + productId
                        + " (" + product.getName() + "): " + currentQty + " -> " + product.getQuantity()
        );
    }

    public void restoreInventory(Long productId, Integer quantity) {
        if (productId == null || productId <= 0 || quantity == null || quantity <= 0) {
            throw new IllegalArgumentException(
                    "Dữ liệu hoàn tồn kho không hợp lệ: productId=" + productId + ", quantity=" + quantity
            );
        }
        Product product = findEntityById(productId);
        int currentQty = product.getQuantity() != null ? product.getQuantity() : 0;
        product.setQuantity(currentQty + quantity);
        repository.save(product);
        System.out.println(
                "ProductService - Đã hoàn tồn kho sản phẩm #" + productId
                        + " (" + product.getName() + "): " + currentQty + " -> " + product.getQuantity()
        );
    }

    public List<ProductResponse> findLowStockProducts(int threshold) {
        return repository.findAll().stream()
                .filter(p -> p.getQuantity() != null && p.getQuantity() <= threshold)
                .map(this::toResponse)
                .toList();
    }
}
