package com.jeevitha.inventory.ai.dto;

/**
 * Forecast output for one product.
 *
 * The project uses transparent statistical AI so it can run locally without
 * API keys: recent OUT transactions are converted into demand rate, stockout
 * timing, risk level, and reorder advice.
 */
public record DemandForecast(
        Long productId,
        String productName,
        String sku,
        int currentStock,
        int reorderThreshold,
        int lookbackDays,
        int leadTimeDays,
        int totalDemand,
        double averageDailyDemand,
        double projectedDemandDuringLeadTime,
        double daysUntilStockout,
        int recommendedReorderQuantity,
        String riskLevel,
        String recommendation
) {
}
