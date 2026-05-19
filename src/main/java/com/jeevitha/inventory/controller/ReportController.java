package com.jeevitha.inventory.controller;

import com.jeevitha.inventory.config.ApiResponse;
import com.jeevitha.inventory.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * ReportController — endpoints for inventory analytics and summaries.
 */
@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ProductService productService;

    /**
     * GET /api/reports/summary
     * Returns a high-level inventory health summary:
     * - Total products
     * - Low-stock item count
     * - Total inventory value (price x quantity)
     * - Health status: HEALTHY / WARNING / CRITICAL
     */
    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getInventorySummary() {
        Map<String, Object> summary = productService.getInventorySummary();
        return ResponseEntity.ok(ApiResponse.success("Inventory summary generated", summary));
    }
}
