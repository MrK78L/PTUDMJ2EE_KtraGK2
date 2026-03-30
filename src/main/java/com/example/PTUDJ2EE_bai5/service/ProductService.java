package com.example.PTUDJ2EE_bai5.service;

import com.example.PTUDJ2EE_bai5.model.Category;
import com.example.PTUDJ2EE_bai5.model.Product;
import com.example.PTUDJ2EE_bai5.repository.CategoryRepository;
import com.example.PTUDJ2EE_bai5.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {
    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    /**
     * Câu 1 + 2 + 3 + 4: Search / Pagination / Sort / Filter by category
     */
    public Page<Product> searchProducts(String keyword, Integer categoryId, String sort, int page, int size) {
        // Build sort
        Sort sortObj;
        if ("price_asc".equals(sort)) {
            sortObj = Sort.by(Sort.Order.asc("price"));
        } else if ("price_desc".equals(sort)) {
            sortObj = Sort.by(Sort.Order.desc("price"));
        } else {
            sortObj = Sort.by(Sort.Order.asc("id"));
        }

        Pageable pageable = PageRequest.of(page, size, sortObj);

        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        boolean hasCategory = categoryId != null && categoryId > 0;

        String kw = (keyword != null) ? keyword.trim() : "";

        if (hasKeyword && hasCategory) {
            Category category = categoryRepository.findById(categoryId).orElse(null);
            if (category == null) return Page.empty(pageable);
            return productRepository.findByNameContainingIgnoreCaseAndCategory(kw, category, pageable);
        } else if (hasKeyword) {
            return productRepository.findByNameContainingIgnoreCase(kw, pageable);
        } else if (hasCategory) {
            Category category = categoryRepository.findById(categoryId).orElse(null);
            if (category == null) return Page.empty(pageable);
            return productRepository.findByCategory(category, pageable);
        } else {
            return productRepository.findAll(pageable);
        }
    }

    public void saveProduct(Product product) {
        productRepository.save(product);
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id).orElse(null);
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    public List<Product> getFeaturedProducts() {
        Pageable pageable = PageRequest.of(0, 8, Sort.by(Sort.Order.desc("id")));
        return productRepository.findAll(pageable).getContent();
    }

    public List<Product> getRecentProducts(int count) {
        Pageable pageable = PageRequest.of(0, count, Sort.by(Sort.Order.desc("id")));
        return productRepository.findAll(pageable).getContent();
    }
}