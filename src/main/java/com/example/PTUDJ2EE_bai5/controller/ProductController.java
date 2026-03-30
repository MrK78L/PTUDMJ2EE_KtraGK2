package com.example.PTUDJ2EE_bai5.controller;

import com.example.PTUDJ2EE_bai5.model.Product;
import com.example.PTUDJ2EE_bai5.service.CategoryService;
import com.example.PTUDJ2EE_bai5.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 * Public product shop - accessible by everyone (guests + users)
 * Search, filter, sort, pagination, add to cart
 */
@Controller
@RequestMapping("/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryService categoryService;

    /**
     * Câu 1+2+3+4: Public product list with search / sort / category filter / pagination
     */
    @GetMapping({"", "/"})
    public String listProducts(
            @RequestParam(value = "keyword", defaultValue = "") String keyword,
            @RequestParam(value = "categoryId", defaultValue = "0") Integer categoryId,
            @RequestParam(value = "sort", defaultValue = "") String sort,
            @RequestParam(value = "page", defaultValue = "0") int page,
            Model model) {


        int size = 5; // 5 products per page (Câu 2)
        Page<Product> productPage = productService.searchProducts(keyword, categoryId, sort, page, size);

        model.addAttribute("products", productPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", productPage.getTotalPages());
        model.addAttribute("totalItems", productPage.getTotalElements());
        model.addAttribute("keyword", keyword);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("sort", sort);
        model.addAttribute("categories", categoryService.getAllCategories());

        return "shop/product-list";
    }
}
