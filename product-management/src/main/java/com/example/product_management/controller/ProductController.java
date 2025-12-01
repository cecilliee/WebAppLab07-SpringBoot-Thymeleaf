package com.example.product_management.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.product_management.entity.Product;
import com.example.product_management.service.ProductService;

@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    @Autowired
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // 1. LIST ALL (Cũng cần phân trang cho đồng bộ)
    @GetMapping
    public String listProducts(
            @RequestParam(defaultValue = "0") int page, // Trang số mấy (bắt đầu từ 0)
            @RequestParam(defaultValue = "5") int size, // Bao nhiêu sp/trang
            Model model) {

        // Tạo đối tượng phân trang
        Pageable pageable = PageRequest.of(page, size);

        // Gọi Service lấy trang dữ liệu
        Page<Product> productPage = productService.getAllProducts(pageable);

        // Đưa dữ liệu ra view
        model.addAttribute("products", productPage.getContent()); // Chỉ lấy list sp của trang hiện tại
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", productPage.getTotalPages());

        // Gửi categories để vẽ dropdown
        model.addAttribute("categories", productService.getAllCategories());

        return "product-list";
    }

    // 2. FORM THÊM MỚI
    @GetMapping("/new")
    public String showNewForm(Model model) {
        Product product = new Product();
        model.addAttribute("product", product);
        return "product-form";
    }

    // 3. FORM CHỈNH SỬA
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return productService.getProductById(id)
                .map(product -> {
                    model.addAttribute("product", product);
                    return "product-form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Product not found");
                    return "redirect:/products";
                });
    }

    // 4. LƯU SẢN PHẨM
    @PostMapping("/save")
    public String saveProduct(@ModelAttribute("product") Product product, RedirectAttributes redirectAttributes) {
        try {
            productService.saveProduct(product);
            redirectAttributes.addFlashAttribute("message",
                    product.getId() == null ? "Product added successfully!" : "Product updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error saving product: " + e.getMessage());
        }
        return "redirect:/products";
    }

    // 5. XÓA SẢN PHẨM
    @GetMapping("/delete/{id}")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            productService.deleteProduct(id);
            redirectAttributes.addFlashAttribute("message", "Product deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting product: " + e.getMessage());
        }
        return "redirect:/products";
    }

    // 6. TÌM KIẾM (Đã sửa lỗi và thêm phân trang)
    @GetMapping("/search")
    public String searchProducts(
            @RequestParam(required = false) String keyword, // Input tìm nhanh
            @RequestParam(required = false) String name, // Input nâng cao
            @RequestParam(required = false) String category, // Input nâng cao
            @RequestParam(required = false) BigDecimal minPrice, // Input nâng cao
            @RequestParam(required = false) BigDecimal maxPrice, // Input nâng cao
            @RequestParam(defaultValue = "0") int page, // <--- Trang hiện tại
            @RequestParam(defaultValue = "5") int size, // <--- Kích thước trang
            Model model) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Product> productPage;

        // TRƯỜNG HỢP 1: Tìm kiếm nhanh
        if (keyword != null && !keyword.trim().isEmpty()) {
            // Tái sử dụng hàm search nâng cao nhưng chỉ truyền name (hoặc keyword tùy logic service)
            // Ở đây giả sử ta tìm keyword trong name
            productPage = productService.searchProducts(keyword, null, null, null, pageable);
            model.addAttribute("keyword", keyword);
        } // TRƯỜNG HỢP 2: Tìm kiếm nâng cao
        else if (name != null || category != null || minPrice != null || maxPrice != null) {
            productPage = productService.searchProducts(name, category, minPrice, maxPrice, pageable);
        } // TRƯỜNG HỢP 3: Không tìm gì cả
        else {
            productPage = productService.getAllProducts(pageable);
        }

        // Gửi dữ liệu xuống View
        model.addAttribute("products", productPage.getContent()); // Quan trọng: .getContent()
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", productPage.getTotalPages());

        model.addAttribute("categories", productService.getAllCategories());

        // Giữ lại giá trị trong form
        model.addAttribute("name", name);
        model.addAttribute("selectedCategory", category);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);

        return "product-list";
    }
}
