package com.jeevitha.inventory.ai.dto;

import java.util.List;

public record InventoryAiDashboard(
        long totalProducts,
        long productsNeedingReorder,
        long criticalProducts,
        double averageStockoutDays,
        List<ReorderRecommendation> topRecommendations,
        List<StockAnomaly> recentAnomalies
) {
}
