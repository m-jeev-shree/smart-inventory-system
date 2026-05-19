package com.jeevitha.inventory;

import com.jeevitha.inventory.ai.AiInventoryService;
import com.jeevitha.inventory.ai.dto.DemandForecast;
import com.jeevitha.inventory.ai.dto.StockAnomaly;
import com.jeevitha.inventory.model.Product;
import com.jeevitha.inventory.model.StockTransaction;
import com.jeevitha.inventory.repository.ProductRepository;
import com.jeevitha.inventory.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("AI Inventory Service Tests")
class AiInventoryServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private AiInventoryService aiInventoryService;

    private Product product;

    @BeforeEach
    void setUp() {
        product = new Product();
        product.setId(1L);
        product.setName("Wireless Mouse");
        product.setSku("MOU-001");
        product.setPrice(new BigDecimal("799.00"));
        product.setStockQuantity(20);
        product.setReorderThreshold(5);
    }

    @Test
    @DisplayName("forecastDemand: should calculate average demand and critical reorder advice")
    void forecastDemand_CalculatesDemandAndReorderAdvice() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(transactionRepository.findByProductIdAndTransactionTypeAndCreatedAtAfter(
                eq(1L), eq(StockTransaction.TransactionType.OUT), any(LocalDateTime.class)))
                .thenReturn(List.of(
                        transaction(product, StockTransaction.TransactionType.OUT, 15),
                        transaction(product, StockTransaction.TransactionType.OUT, 15)
                ));

        DemandForecast forecast = aiInventoryService.forecastDemand(1L, 10, 7);

        assertEquals(30, forecast.totalDemand());
        assertEquals(3.0, forecast.averageDailyDemand());
        assertEquals("CRITICAL", forecast.riskLevel());
        assertEquals(15, forecast.recommendedReorderQuantity());
    }

    @Test
    @DisplayName("detectAnomalies: should flag unusually large stock movements")
    void detectAnomalies_FlagsLargeMovement() {
        when(transactionRepository.findByCreatedAtAfter(any(LocalDateTime.class)))
                .thenReturn(List.of(
                        transaction(product, StockTransaction.TransactionType.OUT, 5),
                        transaction(product, StockTransaction.TransactionType.OUT, 6),
                        transaction(product, StockTransaction.TransactionType.OUT, 7),
                        transaction(product, StockTransaction.TransactionType.OUT, 80)
                ));

        List<StockAnomaly> anomalies = aiInventoryService.detectAnomalies(30);

        assertFalse(anomalies.isEmpty());
        assertEquals(80, anomalies.get(0).quantity());
        assertEquals("Wireless Mouse", anomalies.get(0).productName());
    }

    private StockTransaction transaction(Product product,
                                         StockTransaction.TransactionType type,
                                         int quantity) {
        StockTransaction transaction = new StockTransaction();
        transaction.setId((long) quantity);
        transaction.setProduct(product);
        transaction.setTransactionType(type);
        transaction.setQuantity(quantity);
        transaction.setCreatedAt(LocalDateTime.now());
        return transaction;
    }
}
