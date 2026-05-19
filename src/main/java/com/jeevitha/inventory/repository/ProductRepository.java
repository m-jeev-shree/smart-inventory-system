package com.jeevitha.inventory.repository;

import com.jeevitha.inventory.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * ProductRepository — data access layer for Product entity.
 * Extends JpaRepository to get built-in CRUD + pagination methods.
 * Custom queries use JPQL (Java Persistence Query Language).
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // Find product by SKU (unique identifier used in enterprise systems)
    Optional<Product> findBySku(String sku);

    // Search by product name (case-insensitive, partial match)
    Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);

    // Get all products in a category
    Page<Product> findByCategoryId(Long categoryId, Pageable pageable);

    // Low-stock alert — products where current stock is at or below reorder threshold
    @Query("SELECT p FROM Product p WHERE p.stockQuantity <= p.reorderThreshold")
    List<Product> findLowStockProducts();

    // Check if a SKU already exists (used during product creation to prevent duplicates)
    boolean existsBySku(String sku);

    // Count products in a category (used in category deletion checks)
    long countByCategoryId(Long categoryId);

    // Inventory report — total stock value across all products
    @Query("SELECT SUM(p.price * p.stockQuantity) FROM Product p")
    Double calculateTotalInventoryValue();
}
