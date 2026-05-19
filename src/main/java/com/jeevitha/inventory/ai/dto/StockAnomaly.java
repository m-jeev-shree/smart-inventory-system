package com.jeevitha.inventory.ai.dto;

import java.time.LocalDateTime;

public record StockAnomaly(
        Long transactionId,
        Long productId,
        String productName,
        String sku,
        String transactionType,
        int quantity,
        LocalDateTime createdAt,
        double averageMovement,
        double anomalyScore,
        String severity,
        String explanation
) {
}
