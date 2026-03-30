package com.example.PTUDJ2EE_bai5.controller;

import com.example.PTUDJ2EE_bai5.model.Category;
import com.example.PTUDJ2EE_bai5.model.Product;
import com.example.PTUDJ2EE_bai5.service.CategoryService;
import com.example.PTUDJ2EE_bai5.service.ProductService;
import com.example.PTUDJ2EE_bai5.util.ImageUploadUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;

/**
 * Admin panel - chỉ ADMIN mới truy cập được
 * Tất cả các route bắt đầu bằng /admin
 */
@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private ImageUploadUtil imageUploadUtil;

    // ════════════════════════════════════
    // DASHBOARD
    // ════════════════════════════════════

    @GetMapping({"", "/"})
    public String dashboard(Model model) {
        long productCount = productService.getAllProducts().size();
        long categoryCount = categoryService.getAllCategories().size();
        model.addAttribute("productCount", productCount);
        model.addAttribute("categoryCount", categoryCount);
        model.addAttribute("recentProducts", productService.getRecentProducts(5));
        return "admin/dashboard";
    }

    // ════════════════════════════════════
    // PRODUCTS CRUD
    // ════════════════════════════════════

    @GetMapping("/products")
    public String listProducts(
            @RequestParam(value = "keyword", defaultValue = "") String keyword,
            @RequestParam(value = "page", defaultValue = "0") int page,
            Model model) {
        var productPage = productService.searchProducts(keyword, null, "", page, 10);
        model.addAttribute("products", productPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", productPage.getTotalPages());
        model.addAttribute("totalItems", productPage.getTotalElements());
        model.addAttribute("keyword", keyword);
        return "admin/product/list";
    }

    @GetMapping("/products/add")
    public String showAddProduct(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryService.getAllCategories());
        return "admin/product/add";
    }

    @PostMapping("/products/save")
    public String saveProduct(@Valid @ModelAttribute("product") Product product,
                              BindingResult result,
                              @RequestParam("uploadFile") MultipartFile uploadFile,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.getAllCategories());
            return product.getId() != null ? "admin/product/edit" : "admin/product/add";
        }
        if (uploadFile != null && !uploadFile.isEmpty()) {
            try {
                String filename = imageUploadUtil.uploadImage(uploadFile);
                product.setImageFileName(filename);
                // Set the display URL so templates can use product.image consistently
                product.setImage("/uploads/" + filename);
            } catch (IOException e) {
                model.addAttribute("error", "Lỗi upload ảnh: " + e.getMessage());
                model.addAttribute("categories", categoryService.getAllCategories());
                return product.getId() != null ? "admin/product/edit" : "admin/product/add";
            }
        } else if (product.getImageFileName() != null && !product.getImageFileName().isEmpty()
                && (product.getImage() == null || product.getImage().isEmpty())) {
            // Giữ lại ảnh cũ đã upload nếu không có URL mới
            product.setImage("/uploads/" + product.getImageFileName());
        }
        boolean isEdit = product.getId() != null;
        productService.saveProduct(product);
        redirectAttributes.addFlashAttribute("success",
                isEdit ? "Cập nhật sản phẩm thành công!" : "Thêm sản phẩm thành công!");
        return "redirect:/admin/products";
    }

    @GetMapping("/products/edit/{id}")
    public String showEditProduct(@PathVariable("id") Long id, Model model) {
        Product product = productService.getProductById(id);
        if (product == null) return "redirect:/admin/products";
        model.addAttribute("product", product);
        model.addAttribute("categories", categoryService.getAllCategories());
        return "admin/product/edit";
    }

    @GetMapping("/products/delete/{id}")
    public String deleteProduct(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        Product product = productService.getProductById(id);
        if (product != null && product.getImageFileName() != null && !product.getImageFileName().isEmpty()) {
            try { imageUploadUtil.deleteImage(product.getImageFileName()); } catch (IOException ignored) {}
        }
        productService.deleteProduct(id);
        redirectAttributes.addFlashAttribute("success", "Đã xóa sản phẩm thành công!");
        return "redirect:/admin/products";
    }

    // ════════════════════════════════════
    // CATEGORIES CRUD
    // ════════════════════════════════════

    @GetMapping("/categories")
    public String listCategories(Model model,
                                 @RequestParam(value = "success", required = false) String success,
                                 @RequestParam(value = "error", required = false) String error) {
        model.addAttribute("categories", categoryService.getAllCategoriesWithProductCount());
        if (success != null) model.addAttribute("success", "Thao tác thành công!");
        if (error != null) model.addAttribute("error", "Không thể xóa danh mục có sản phẩm!");
        return "admin/category/list";
    }

    @GetMapping("/categories/add")
    public String showAddCategory(Model model) {
        model.addAttribute("category", new Category());
        return "admin/category/add";
    }

    @PostMapping("/categories/save")
    public String saveCategory(@Valid @ModelAttribute("category") Category category,
                               BindingResult result,
                               RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "admin/category/add";
        }
        boolean isEdit = category.getId() != null;
        categoryService.saveCategory(category);
        redirectAttributes.addFlashAttribute("success",
                isEdit ? "Cập nhật danh mục thành công!" : "Thêm danh mục thành công!");
        return "redirect:/admin/categories";
    }

    @GetMapping("/categories/edit/{id}")
    public String showEditCategory(@PathVariable("id") Integer id, Model model) {
        Category category = categoryService.getCategoryById(id);
        if (category == null) return "redirect:/admin/categories";
        model.addAttribute("category", category);
        return "admin/category/edit";
    }

    @GetMapping("/categories/delete/{id}")
    public String deleteCategory(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        if (categoryService.canDeleteCategory(id)) {
            categoryService.deleteCategory(id);
            redirectAttributes.addFlashAttribute("success", "Đã xóa danh mục!");
        } else {
            redirectAttributes.addFlashAttribute("error", "Không thể xóa danh mục đang có sản phẩm!");
        }
        return "redirect:/admin/categories";
    }
}
