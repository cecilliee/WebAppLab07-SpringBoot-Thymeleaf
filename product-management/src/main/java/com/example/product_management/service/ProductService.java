package com.example.product_management.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.example.product_management.entity.Product;

public interface ProductService {

    // 1. Lấy tất cả có phân trang
    Page<Product> getAllProducts(Pageable pageable);

    // 2. Tìm kiếm nâng cao có phân trang
    Page<Product> searchProducts(String name, String category, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);

    // 3. Các hàm CRUD cơ bản (Bắt buộc phải có để Controller không báo lỗi)
    Optional<Product> getProductById(Long id);

    Product saveProduct(Product product);

    void deleteProduct(Long id);

    // 4. Lấy danh sách category
    List<String> getAllCategories();

    // 5. Hàm search cũ (nếu muốn giữ lại để tương thích ngược, không thì xóa cũng được nhưng phải xóa ở Impl nữa)
    List<Product> searchProducts(String keyword);
}
