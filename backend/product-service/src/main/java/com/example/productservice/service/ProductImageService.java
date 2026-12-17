package com.example.productservice.service;

import com.example.productservice.entity.Product;
import com.example.productservice.entity.ProductImage;
import com.example.productservice.repository.ProductImageRepository;
import com.example.productservice.repository.ProductRepository;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@Service
@Transactional
public class ProductImageService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            ".jpg", ".jpeg", ".png", ".webp", ".gif", ".avif"
    );

    private final ProductImageRepository repository;
    private final ProductRepository productRepository;
    private final Path productUploadDir;

    public ProductImageService(
            ProductImageRepository repository,
            ProductRepository productRepository,
            @Value("${app.upload.dir:uploads}") String uploadDir) {
        this.repository = repository;
        this.productRepository = productRepository;
        this.productUploadDir = Paths.get(uploadDir, "products").toAbsolutePath().normalize();
    }

    public List<ProductImage> getAll() {
        return repository.findAll();
    }

    public List<ProductImage> getByProductId(Long productId) {
        return repository.findByProductIdOrderByIdAsc(productId);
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

    public List<ProductImage> uploadImages(Long productId, List<MultipartFile> files) {
        if (productId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mã sản phẩm không được để trống");
        }
        if (files == null || files.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vui lòng chọn ít nhất một hình ảnh");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy sản phẩm: " + productId));

        try {
            Files.createDirectories(productUploadDir);
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Không thể tạo thư mục lưu ảnh");
        }

        List<ProductImage> savedImages = new ArrayList<>();
        for (MultipartFile file : files) {
            if (file == null || file.isEmpty()) {
                continue;
            }
            validateImageFile(file);

            String extension = extractSafeExtension(file.getOriginalFilename(), file.getContentType());
            String storedFilename = "product-" + productId + "-" + UUID.randomUUID().toString().substring(0, 8) + extension;
            Path targetPath = productUploadDir.resolve(storedFilename).normalize();
            if (!targetPath.startsWith(productUploadDir)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tên file không hợp lệ");
            }

            try {
                Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ex) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Không thể lưu file ảnh lên máy chủ");
            }

            String imageUrl = ServletUriComponentsBuilder.fromCurrentContextPath()
                    .path("/uploads/products/")
                    .path(storedFilename)
                    .toUriString();

            ProductImage entity = new ProductImage();
            entity.setProduct(product);
            entity.setImageUrl(imageUrl);
            savedImages.add(repository.save(entity));
        }

        if (savedImages.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Không có file ảnh hợp lệ để tải lên");
        }

        return savedImages;
    }

    private void validateImageFile(MultipartFile file) {
        String contentType = file.getContentType();
        String originalName = file.getOriginalFilename();
        String ext = extractExtensionOnly(originalName);

        boolean validMime = contentType != null && contentType.toLowerCase(Locale.ROOT).startsWith("image/");
        boolean validExt = !ext.isEmpty() && ALLOWED_EXTENSIONS.contains(ext);
        if (!validMime && !validExt) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Chỉ hỗ trợ tải lên file hình ảnh (JPG, PNG, WEBP, GIF, AVIF)"
            );
        }
    }

    private String extractExtensionOnly(String filename) {
        if (filename == null) {
            return "";
        }
        int dot = filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) {
            return "";
        }
        return filename.substring(dot).toLowerCase(Locale.ROOT);
    }

    private String extractSafeExtension(String originalFilename, String contentType) {
        String ext = extractExtensionOnly(originalFilename);
        if (ALLOWED_EXTENSIONS.contains(ext)) {
            return ext;
        }
        if (contentType != null) {
            String ct = contentType.toLowerCase(Locale.ROOT);
            if (ct.contains("png")) return ".png";
            if (ct.contains("webp")) return ".webp";
            if (ct.contains("gif")) return ".gif";
            if (ct.contains("avif")) return ".avif";
        }
        return ".jpg";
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
        ProductImage existing = getById(id);
        deleteStoredFileIfLocal(existing.getImageUrl());
        repository.delete(existing);
    }

    private void deleteStoredFileIfLocal(String imageUrl) {
        if (imageUrl == null) {
            return;
        }
        String marker = "/uploads/products/";
        int idx = imageUrl.indexOf(marker);
        if (idx < 0) {
            return;
        }
        String filename = imageUrl.substring(idx + marker.length());
        if (filename.isBlank() || filename.contains("/") || filename.contains("\\") || filename.contains("..")) {
            return;
        }
        try {
            Path target = productUploadDir.resolve(filename).normalize();
            if (target.startsWith(productUploadDir)) {
                Files.deleteIfExists(target);
            }
        } catch (IOException ignored) {
            // Best-effort file cleanup
        }
    }
}
