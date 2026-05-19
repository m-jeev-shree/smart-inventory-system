package com.jeevitha.inventory.controller;

import com.jeevitha.inventory.config.ApiResponse;
import com.jeevitha.inventory.model.Product;
import com.jeevitha.inventory.model.StockTransaction;
import com.jeevitha.inventory.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * ProductController — REST API endpoints for product management.
 *
 * HTTP layer responsibilities:
 *  - Map URL paths to methods
 *  - Parse request parameters
 *  - Return correct HTTP status codes
 *  - Delegate all business logic to ProductService
 *
 * The controller stays thin — no business logic lives here.
 */
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    /**
     * GET /api/products?page=0&size=10&sort=name,asc
     * Returns paginated list of all products.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<Product>>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Product> products = productService.getAllProducts(pageable);
        return ResponseEntity.ok(ApiResponse.success("Products retrieved successfully", products));
    }

    /**
     * GET /api/products/{id}
     * Returns a single product by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Product>> getProductById(@PathVariable Long id) {
        Product product = productService.getProductById(id);
        return ResponseEntity.ok(ApiResponse.success("Product found", product));
    }

    /**
     * GET /api/products/search?name=keyboard
     * Searches products by name (partial, case-insensitive).
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<Product>>> searchProducts(
            @RequestParam String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Product> results = productService.searchByName(name, pageable);
        return ResponseEntity.ok(ApiResponse.success(
                results.getTotalElements() + " product(s) found", results));
    }

    /**
     * GET /api/products/category/{categoryId}
     * Returns all products in a given category.
     */
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<ApiResponse<Page<Product>>> getByCategory(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Product> products = productService.getProductsByCategory(categoryId, pageable);
        return ResponseEntity.ok(ApiResponse.success("Products by category", products));
    }

    /**
     * GET /api/products/low-stock
     * Returns all products where stock <= reorderThreshold.
     */
    @GetMapping("/low-stock")
    public ResponseEntity<ApiResponse<List<Product>>> getLowStockProducts() {
        List<Product> products = productService.getLowStockProducts();
        String message = products.isEmpty()
                ? "No low-stock items. Inventory is healthy!"
                : products.size() + " low-stock item(s) require attention.";
        return ResponseEntity.ok(ApiResponse.success(message, products));
    }

    /**
     * POST /api/products
     * Creates a new product. Request body is validated with @Valid.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<Product>> createProduct(@Valid @RequestBody Product product) {
        Product created = productService.createProduct(product);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Product created successfully", created));
    }

    /**
     * PUT /api/products/{id}
     * Updates an existing product's details.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Product>> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody Product product) {
        Product updated = productService.updateProduct(id, product);
        return ResponseEntity.ok(ApiResponse.success("Product updated successfully", updated));
    }

    /**
     * DELETE /api/products/{id}
     * Deletes a product.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok(ApiResponse.success("Product deleted successfully", null));
    }

    /**
     * POST /api/products/{id}/transactions
     * Records a stock movement — IN (restock) or OUT (dispatch/sale).
     *
     * Request body example:
     * { "transactionType": "IN", "quantity": 50, "notes": "Supplier delivery" }
     */
    @PostMapping("/{id}/transactions")
    public ResponseEntity<ApiResponse<StockTransaction>> recordTransaction(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {

        StockTransaction.TransactionType type = StockTransaction.TransactionType
                .valueOf(request.get("transactionType").toString().toUpperCase());
        int quantity = Integer.parseInt(request.get("quantity").toString());
        String notes = request.getOrDefault("notes", "").toString();

        StockTransaction txn = productService.recordTransaction(id, type, quantity, notes);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Stock transaction recorded", txn));
    }
}
