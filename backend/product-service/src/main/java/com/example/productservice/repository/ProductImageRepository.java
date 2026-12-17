package com.example.productservice.repository;

import com.example.productservice.entity.ProductImage;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductImageRepository extends JpaRepository<ProductImage, Long> {

    boolean existsByProductId(Long productId);

    List<ProductImage> findByProductIdOrderByIdAsc(Long productId);
}
