package com.example.PTUDJ2EE_bai5.repository;

import com.example.PTUDJ2EE_bai5.model.Product;
import com.example.PTUDJ2EE_bai5.model.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
    long countByCategory(Category category);

    // Search by name only
    Page<Product> findByNameContainingIgnoreCase(String keyword, Pageable pageable);

    // Filter by category only
    Page<Product> findByCategory(Category category, Pageable pageable);

    // Search by name AND filter by category
    Page<Product> findByNameContainingIgnoreCaseAndCategory(String keyword, Category category, Pageable pageable);

    // All products with pagination
    Page<Product> findAll(Pageable pageable);
}
