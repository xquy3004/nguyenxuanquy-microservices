package com.example.productservice.controller;

import com.example.productservice.entity.ProductImage;
import com.example.productservice.service.ProductImageService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/product-images")
public class ProductImageController {

    private final ProductImageService service;

    public ProductImageController(ProductImageService service) {
        this.service = service;
    }

    @GetMapping
    public List<ProductImage> getAll() {
        return service.getAll();
    }

    @GetMapping("/product/{productId}")
    public List<ProductImage> getByProductId(@PathVariable Long productId) {
        return service.getByProductId(productId);
    }

    @GetMapping("/{id}")
    public ProductImage getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductImage create(@Valid @RequestBody ProductImage input) {
        return service.create(input);
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public List<ProductImage> upload(
            @RequestParam("productId") Long productId,
            @RequestParam("files") List<MultipartFile> files) {
        return service.uploadImages(productId, files);
    }

    @PutMapping("/{id}")
    public ProductImage update(@PathVariable Long id, @Valid @RequestBody ProductImage input) {
        return service.update(id, input);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
