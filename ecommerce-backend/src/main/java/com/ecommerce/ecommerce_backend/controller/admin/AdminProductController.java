package com.ecommerce.ecommerce_backend.controller.admin;

import com.ecommerce.ecommerce_backend.model.Product;
import com.ecommerce.ecommerce_backend.repository.ProductRepository;
import com.ecommerce.ecommerce_backend.util.AdminAuthUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/admin/products")
public class AdminProductController {

    private final ProductRepository productRepository;
    private final AdminAuthUtil adminAuthUtil;

    public AdminProductController(ProductRepository productRepository, AdminAuthUtil adminAuthUtil) {
        this.productRepository = productRepository;
        this.adminAuthUtil = adminAuthUtil;
    }

    @GetMapping
    public Page<Product> getAllProducts(
            @RequestHeader("X-ADMIN-ID") Long adminId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        adminAuthUtil.validateAdmin(adminId);
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return productRepository.findAll(pageable);
    }

    @DeleteMapping("/{productId}")
    public Map<String, String> deleteProduct(
            @PathVariable Long productId,
            @RequestHeader("X-ADMIN-ID") Long adminId) {

        adminAuthUtil.validateAdmin(adminId);

        if (!productRepository.existsById(productId)) {
            throw new RuntimeException("Product not found");
        }

        productRepository.deleteById(productId);
        return Map.of("message", "Product deleted successfully");
    }
}
