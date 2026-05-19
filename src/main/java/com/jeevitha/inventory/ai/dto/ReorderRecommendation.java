package com.jeevitha.inventory.ai.dto;

public record ReorderRecommendation(
        Long productId,
        String productName,
        String sku,
        int currentStock,
        int reorderThreshold,
        double averageDailyDemand,
        double daysUntilStockout,
        int recommendedOrderQuantity,
        String priority,
        String reason
) {
}
