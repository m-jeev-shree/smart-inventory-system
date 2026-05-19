package com.jeevitha.inventory;

import com.jeevitha.inventory.config.GlobalExceptionHandler.BusinessException;
import com.jeevitha.inventory.config.GlobalExceptionHandler.ResourceNotFoundException;
import com.jeevitha.inventory.model.Category;
import com.jeevitha.inventory.model.Product;
import com.jeevitha.inventory.model.StockTransaction;
import com.jeevitha.inventory.repository.CategoryRepository;
import com.jeevitha.inventory.repository.ProductRepository;
import com.jeevitha.inventory.repository.TransactionRepository;
import com.jeevitha.inventory.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * ProductServiceTest — unit tests for the business logic layer.
 *
 * Uses Mockito to mock dependencies (repositories) so we test ONLY the service logic,
 * not the database. This is the standard enterprise testing approach — fast, isolated,
 * deterministic.
 *
 * Pattern: Arrange → Act → Assert (AAA)
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ProductService Unit Tests")
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private ProductService productService;

    private Product sampleProduct;
    private Category sampleCategory;

    @BeforeEach
    void setUp() {
        sampleCategory = new Category();
        sampleCategory.setId(1L);
        sampleCategory.setName("Electronics");

        sampleProduct = new Product();
        sampleProduct.setId(1L);
        sampleProduct.setName("Wireless Keyboard");
        sampleProduct.setSku("WKB-001");
        sampleProduct.setPrice(new BigDecimal("1299.99"));
        sampleProduct.setStockQuantity(50);
        sampleProduct.setReorderThreshold(10);
        sampleProduct.setCategory(sampleCategory);
    }

    // ---- getProductById tests ----

    @Test
    @DisplayName("getProductById: should return product when valid ID given")
    void getProductById_ValidId_ReturnsProduct() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));

        // Act
        Product result = productService.getProductById(1L);

        // Assert
        assertNotNull(result);
        assertEquals("Wireless Keyboard", result.getName());
        assertEquals("WKB-001", result.getSku());
        verify(productRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("getProductById: should throw ResourceNotFoundException when ID not found")
    void getProductById_InvalidId_ThrowsNotFoundException() {
        // Arrange
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> productService.getProductById(99L)
        );
        assertTrue(exception.getMessage().contains("99"));
    }

    // ---- createProduct tests ----

    @Test
    @DisplayName("createProduct: should save and return product when SKU is unique")
    void createProduct_UniqueSku_SavesProduct() {
        // Arrange
        when(productRepository.existsBySku("WKB-001")).thenReturn(false);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(sampleCategory));
        when(productRepository.save(any(Product.class))).thenReturn(sampleProduct);

        // Act
        Product result = productService.createProduct(sampleProduct);

        // Assert
        assertNotNull(result);
        assertEquals("WKB-001", result.getSku());
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    @DisplayName("createProduct: should throw BusinessException when SKU already exists")
    void createProduct_DuplicateSku_ThrowsBusinessException() {
        // Arrange
        when(productRepository.existsBySku("WKB-001")).thenReturn(true);

        // Act & Assert
        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> productService.createProduct(sampleProduct)
        );
        assertTrue(exception.getMessage().contains("WKB-001"));
        verify(productRepository, never()).save(any());
    }

    // ---- recordTransaction tests ----

    @Test
    @DisplayName("recordTransaction: IN should increase stock quantity")
    void recordTransaction_TypeIn_IncreasesStock() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));
        when(productRepository.save(any(Product.class))).thenReturn(sampleProduct);
        when(transactionRepository.save(any(StockTransaction.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        // Act
        StockTransaction result = productService.recordTransaction(
                1L, StockTransaction.TransactionType.IN, 20, "Restock");

        // Assert
        assertEquals(70, sampleProduct.getStockQuantity()); // 50 + 20
        assertEquals(StockTransaction.TransactionType.IN, result.getTransactionType());
        assertEquals(20, result.getQuantity());
    }

    @Test
    @DisplayName("recordTransaction: OUT should decrease stock quantity")
    void recordTransaction_TypeOut_DecreasesStock() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));
        when(productRepository.save(any(Product.class))).thenReturn(sampleProduct);
        when(transactionRepository.save(any(StockTransaction.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        // Act
        StockTransaction result = productService.recordTransaction(
                1L, StockTransaction.TransactionType.OUT, 15, "Sale");

        // Assert
        assertEquals(35, sampleProduct.getStockQuantity()); // 50 - 15
        assertEquals(StockTransaction.TransactionType.OUT, result.getTransactionType());
    }

    @Test
    @DisplayName("recordTransaction: OUT should throw when quantity exceeds available stock")
    void recordTransaction_InsufficientStock_ThrowsBusinessException() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));

        // Act & Assert — trying to take out 100 when only 50 available
        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> productService.recordTransaction(
                        1L, StockTransaction.TransactionType.OUT, 100, "Sale")
        );
        assertTrue(exception.getMessage().contains("Insufficient stock"));
        // Stock must NOT have been modified
        assertEquals(50, sampleProduct.getStockQuantity());
        verify(productRepository, never()).save(any());
    }

    // ---- isLowStock derived field test ----

    @Test
    @DisplayName("isLowStock: should return true when stock <= reorderThreshold")
    void isLowStock_StockAtThreshold_ReturnsTrue() {
        sampleProduct.setStockQuantity(10);
        sampleProduct.setReorderThreshold(10);
        assertTrue(sampleProduct.isLowStock());
    }

    @Test
    @DisplayName("isLowStock: should return false when stock > reorderThreshold")
    void isLowStock_StockAboveThreshold_ReturnsFalse() {
        sampleProduct.setStockQuantity(50);
        sampleProduct.setReorderThreshold(10);
        assertFalse(sampleProduct.isLowStock());
    }
}
