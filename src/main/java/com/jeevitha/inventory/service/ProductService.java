package com.jeevitha.inventory.service;

import com.jeevitha.inventory.config.GlobalExceptionHandler.BusinessException;
import com.jeevitha.inventory.config.GlobalExceptionHandler.ResourceNotFoundException;
import com.jeevitha.inventory.model.Category;
import com.jeevitha.inventory.model.Product;
import com.jeevitha.inventory.model.StockTransaction;
import com.jeevitha.inventory.repository.CategoryRepository;
import com.jeevitha.inventory.repository.ProductRepository;
import com.jeevitha.inventory.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * ProductService — contains all business logic for product management.
 *
 * The controller layer handles HTTP concerns.
 * This layer handles WHAT the application does — rules, validations, orchestration.
 *
 * @Transactional ensures database operations are atomic — if anything fails,
 * the entire operation rolls back (important for stock updates).
 */
@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;

    /**
     * Get all products with pagination support.
     */
    @Transactional(readOnly = true)
    public Page<Product> getAllProducts(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    /**
     * Get a single product by ID. Throws 404 if not found.
     */
    @Transactional(readOnly = true)
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with ID: " + id));
    }

    /**
     * Search products by name — partial, case-insensitive match.
     */
    @Transactional(readOnly = true)
    public Page<Product> searchByName(String name, Pageable pageable) {
        return productRepository.findByNameContainingIgnoreCase(name, pageable);
    }

    /**
     * Get all products in a specific category.
     */
    @Transactional(readOnly = true)
    public Page<Product> getProductsByCategory(Long categoryId, Pageable pageable) {
        // Validate category exists first
        categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found with ID: " + categoryId));
        return productRepository.findByCategoryId(categoryId, pageable);
    }

    /**
     * Get all products where stock is at or below the reorder threshold.
     * Used for low-stock alerts.
     */
    @Transactional(readOnly = true)
    public List<Product> getLowStockProducts() {
        return productRepository.findLowStockProducts();
    }

    /**
     * Create a new product.
     * Validates: SKU must be unique, category must exist.
     */
    public Product createProduct(Product product) {
        // Business rule: SKU must be unique across the system
        if (productRepository.existsBySku(product.getSku())) {
            throw new BusinessException(
                    "A product with SKU '" + product.getSku() + "' already exists.");
        }

        // Validate category if provided
        if (product.getCategory() != null && product.getCategory().getId() != null) {
            Category category = categoryRepository.findById(product.getCategory().getId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Category not found with ID: " + product.getCategory().getId()));
            product.setCategory(category);
        }

        return productRepository.save(product);
    }

    /**
     * Update product details.
     * Stock updates should go through recordTransaction(), not here.
     */
    public Product updateProduct(Long id, Product updatedProduct) {
        Product existing = getProductById(id);

        // Check SKU uniqueness only if it's being changed
        if (!existing.getSku().equals(updatedProduct.getSku()) &&
                productRepository.existsBySku(updatedProduct.getSku())) {
            throw new BusinessException(
                    "A product with SKU '" + updatedProduct.getSku() + "' already exists.");
        }

        existing.setName(updatedProduct.getName());
        existing.setDescription(updatedProduct.getDescription());
        existing.setSku(updatedProduct.getSku());
        existing.setPrice(updatedProduct.getPrice());
        existing.setReorderThreshold(updatedProduct.getReorderThreshold());

        // Update category if provided
        if (updatedProduct.getCategory() != null && updatedProduct.getCategory().getId() != null) {
            Category category = categoryRepository.findById(updatedProduct.getCategory().getId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Category not found with ID: " + updatedProduct.getCategory().getId()));
            existing.setCategory(category);
        }

        return productRepository.save(existing);
    }

    /**
     * Delete a product by ID.
     */
    public void deleteProduct(Long id) {
        Product product = getProductById(id);
        productRepository.delete(product);
    }

    /**
     * Record a stock transaction — the core inventory operation.
     *
     * For IN transactions: stockQuantity increases.
     * For OUT transactions: stockQuantity decreases.
     *
     * Business rule: OUT transactions cannot reduce stock below zero.
     *
     * @Transactional is critical here — the product stock update and the
     * transaction record INSERT must succeed or fail together.
     */
    public StockTransaction recordTransaction(Long productId,
                                               StockTransaction.TransactionType type,
                                               int quantity,
                                               String notes) {
        Product product = getProductById(productId);

        if (type == StockTransaction.TransactionType.OUT) {
            if (product.getStockQuantity() < quantity) {
                throw new BusinessException(
                        "Insufficient stock. Available: " + product.getStockQuantity() +
                        ", Requested: " + quantity);
            }
            product.setStockQuantity(product.getStockQuantity() - quantity);
        } else {
            product.setStockQuantity(product.getStockQuantity() + quantity);
        }

        productRepository.save(product);

        StockTransaction transaction = new StockTransaction();
        transaction.setProduct(product);
        transaction.setTransactionType(type);
        transaction.setQuantity(quantity);
        transaction.setNotes(notes);

        return transactionRepository.save(transaction);
    }

    /**
     * Generate inventory summary report.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getInventorySummary() {
        long totalProducts = productRepository.count();
        int lowStockCount = productRepository.findLowStockProducts().size();
        Double totalValue = productRepository.calculateTotalInventoryValue();

        return Map.of(
                "totalProducts", totalProducts,
                "lowStockItems", lowStockCount,
                "totalInventoryValue", totalValue != null ? totalValue : 0.0,
                "healthStatus", lowStockCount == 0 ? "HEALTHY" :
                        (lowStockCount > 5 ? "CRITICAL" : "WARNING")
        );
    }
}
