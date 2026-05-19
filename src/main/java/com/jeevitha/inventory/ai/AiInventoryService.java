package com.jeevitha.inventory.ai;

import com.jeevitha.inventory.ai.dto.DemandForecast;
import com.jeevitha.inventory.ai.dto.InventoryAiDashboard;
import com.jeevitha.inventory.ai.dto.ReorderRecommendation;
import com.jeevitha.inventory.ai.dto.StockAnomaly;
import com.jeevitha.inventory.config.GlobalExceptionHandler.ResourceNotFoundException;
import com.jeevitha.inventory.model.Product;
import com.jeevitha.inventory.model.StockTransaction;
import com.jeevitha.inventory.repository.ProductRepository;
import com.jeevitha.inventory.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AiInventoryService {

    private static final int DEFAULT_LOOKBACK_DAYS = 30;
    private static final int DEFAULT_LEAD_TIME_DAYS = 7;
    private static final int SAFETY_STOCK_DAYS = 3;

    private final ProductRepository productRepository;
    private final TransactionRepository transactionRepository;

    public DemandForecast forecastDemand(Long productId, int lookbackDays, int leadTimeDays) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + productId));

        int safeLookbackDays = normalizePositive(lookbackDays, DEFAULT_LOOKBACK_DAYS);
        int safeLeadTimeDays = normalizePositive(leadTimeDays, DEFAULT_LEAD_TIME_DAYS);
        LocalDateTime since = LocalDateTime.now().minusDays(safeLookbackDays);

        List<StockTransaction> demandTransactions = transactionRepository
                .findByProductIdAndTransactionTypeAndCreatedAtAfter(
                        productId, StockTransaction.TransactionType.OUT, since);

        int totalDemand = demandTransactions.stream()
                .mapToInt(StockTransaction::getQuantity)
                .sum();
        double averageDailyDemand = totalDemand / (double) safeLookbackDays;
        double demandDuringLeadTime = averageDailyDemand * safeLeadTimeDays;
        double daysUntilStockout = averageDailyDemand == 0
                ? 999.0
                : product.getStockQuantity() / averageDailyDemand;

        int recommendedOrderQuantity = calculateReorderQuantity(
                product.getStockQuantity(),
                product.getReorderThreshold(),
                averageDailyDemand,
                safeLeadTimeDays);
        String riskLevel = calculateRiskLevel(product, daysUntilStockout, safeLeadTimeDays);

        return new DemandForecast(
                product.getId(),
                product.getName(),
                product.getSku(),
                product.getStockQuantity(),
                product.getReorderThreshold(),
                safeLookbackDays,
                safeLeadTimeDays,
                totalDemand,
                round(averageDailyDemand),
                round(demandDuringLeadTime),
                round(daysUntilStockout),
                recommendedOrderQuantity,
                riskLevel,
                buildForecastRecommendation(riskLevel, recommendedOrderQuantity, daysUntilStockout)
        );
    }

    public List<ReorderRecommendation> generateReorderPlan(int lookbackDays, int leadTimeDays) {
        return productRepository.findAll().stream()
                .map(product -> forecastDemand(product.getId(), lookbackDays, leadTimeDays))
                .filter(forecast -> forecast.recommendedReorderQuantity() > 0
                        || !"HEALTHY".equals(forecast.riskLevel()))
                .map(this::toRecommendation)
                .sorted(Comparator
                        .comparingInt((ReorderRecommendation item) -> priorityRank(item.priority()))
                        .thenComparingDouble(ReorderRecommendation::daysUntilStockout))
                .toList();
    }

    public List<StockAnomaly> detectAnomalies(int lookbackDays) {
        int safeLookbackDays = normalizePositive(lookbackDays, DEFAULT_LOOKBACK_DAYS);
        LocalDateTime since = LocalDateTime.now().minusDays(safeLookbackDays);
        List<StockTransaction> transactions = transactionRepository.findByCreatedAtAfter(since);

        double averageMovement = transactions.stream()
                .mapToInt(StockTransaction::getQuantity)
                .average()
                .orElse(0);
        double standardDeviation = calculateStandardDeviation(transactions, averageMovement);
        double threshold = averageMovement + (1.5 * standardDeviation);

        return transactions.stream()
                .filter(transaction -> transaction.getQuantity() > threshold && transaction.getProduct() != null)
                .map(transaction -> toAnomaly(transaction, averageMovement, standardDeviation))
                .sorted(Comparator.comparing(StockAnomaly::anomalyScore).reversed())
                .toList();
    }

    public InventoryAiDashboard buildDashboard() {
        List<ReorderRecommendation> reorderPlan = generateReorderPlan(
                DEFAULT_LOOKBACK_DAYS, DEFAULT_LEAD_TIME_DAYS);
        List<StockAnomaly> anomalies = detectAnomalies(DEFAULT_LOOKBACK_DAYS);
        List<DemandForecast> forecasts = productRepository.findAll().stream()
                .map(product -> forecastDemand(product.getId(), DEFAULT_LOOKBACK_DAYS, DEFAULT_LEAD_TIME_DAYS))
                .toList();

        long criticalCount = forecasts.stream()
                .filter(forecast -> "CRITICAL".equals(forecast.riskLevel()))
                .count();
        double averageStockoutDays = forecasts.stream()
                .mapToDouble(DemandForecast::daysUntilStockout)
                .filter(days -> days < 999.0)
                .average()
                .orElse(999.0);

        return new InventoryAiDashboard(
                productRepository.count(),
                reorderPlan.size(),
                criticalCount,
                round(averageStockoutDays),
                reorderPlan.stream().limit(5).toList(),
                anomalies.stream().limit(5).toList()
        );
    }

    private ReorderRecommendation toRecommendation(DemandForecast forecast) {
        return new ReorderRecommendation(
                forecast.productId(),
                forecast.productName(),
                forecast.sku(),
                forecast.currentStock(),
                forecast.reorderThreshold(),
                forecast.averageDailyDemand(),
                forecast.daysUntilStockout(),
                forecast.recommendedReorderQuantity(),
                forecast.riskLevel(),
                forecast.recommendation()
        );
    }

    private StockAnomaly toAnomaly(StockTransaction transaction,
                                   double averageMovement,
                                   double standardDeviation) {
        double anomalyScore = standardDeviation == 0
                ? transaction.getQuantity()
                : (transaction.getQuantity() - averageMovement) / standardDeviation;
        String severity = anomalyScore >= 3 ? "HIGH" : "MEDIUM";
        Product product = transaction.getProduct();

        return new StockAnomaly(
                transaction.getId(),
                product.getId(),
                product.getName(),
                product.getSku(),
                transaction.getTransactionType().name(),
                transaction.getQuantity(),
                transaction.getCreatedAt(),
                round(averageMovement),
                round(anomalyScore),
                severity,
                "Movement is unusually high compared with recent transaction history."
        );
    }

    private int calculateReorderQuantity(int currentStock,
                                         int reorderThreshold,
                                         double averageDailyDemand,
                                         int leadTimeDays) {
        double targetStock = (averageDailyDemand * (leadTimeDays + SAFETY_STOCK_DAYS)) + reorderThreshold;
        int shortage = (int) Math.ceil(targetStock - currentStock);
        return Math.max(0, shortage);
    }

    private String calculateRiskLevel(Product product, double daysUntilStockout, int leadTimeDays) {
        if (product.getStockQuantity() <= product.getReorderThreshold()
                || daysUntilStockout <= leadTimeDays) {
            return "CRITICAL";
        }
        if (daysUntilStockout <= leadTimeDays + SAFETY_STOCK_DAYS) {
            return "WARNING";
        }
        return "HEALTHY";
    }

    private String buildForecastRecommendation(String riskLevel,
                                               int reorderQuantity,
                                               double daysUntilStockout) {
        if ("CRITICAL".equals(riskLevel)) {
            return "Place a purchase order for " + reorderQuantity
                    + " units immediately. Estimated stockout in "
                    + round(daysUntilStockout) + " day(s).";
        }
        if ("WARNING".equals(riskLevel)) {
            return "Prepare replenishment for " + reorderQuantity
                    + " units soon to maintain safety stock.";
        }
        return "Stock level is stable. Continue monitoring demand trends.";
    }

    private double calculateStandardDeviation(List<StockTransaction> transactions, double average) {
        if (transactions.size() < 2) {
            return 0;
        }
        double variance = transactions.stream()
                .mapToDouble(transaction -> Math.pow(transaction.getQuantity() - average, 2))
                .sum() / transactions.size();
        return Math.sqrt(variance);
    }

    private int normalizePositive(int value, int fallback) {
        return value > 0 ? value : fallback;
    }

    private int priorityRank(String priority) {
        return switch (priority) {
            case "CRITICAL" -> 0;
            case "WARNING" -> 1;
            default -> 2;
        };
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
