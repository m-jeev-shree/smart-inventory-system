package com.jeevitha.inventory.ai;

import com.jeevitha.inventory.ai.dto.DemandForecast;
import com.jeevitha.inventory.ai.dto.InventoryAiDashboard;
import com.jeevitha.inventory.ai.dto.ReorderRecommendation;
import com.jeevitha.inventory.ai.dto.StockAnomaly;
import com.jeevitha.inventory.config.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiInventoryController {

    private final AiInventoryService aiInventoryService;

    @GetMapping("/forecast/{productId}")
    public ResponseEntity<ApiResponse<DemandForecast>> forecastDemand(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "30") int lookbackDays,
            @RequestParam(defaultValue = "7") int leadTimeDays) {

        DemandForecast forecast = aiInventoryService.forecastDemand(
                productId, lookbackDays, leadTimeDays);
        return ResponseEntity.ok(ApiResponse.success("AI demand forecast generated", forecast));
    }

    @GetMapping("/reorder-plan")
    public ResponseEntity<ApiResponse<List<ReorderRecommendation>>> reorderPlan(
            @RequestParam(defaultValue = "30") int lookbackDays,
            @RequestParam(defaultValue = "7") int leadTimeDays) {

        List<ReorderRecommendation> plan = aiInventoryService.generateReorderPlan(
                lookbackDays, leadTimeDays);
        return ResponseEntity.ok(ApiResponse.success("AI reorder plan generated", plan));
    }

    @GetMapping("/anomalies")
    public ResponseEntity<ApiResponse<List<StockAnomaly>>> anomalies(
            @RequestParam(defaultValue = "30") int lookbackDays) {

        List<StockAnomaly> anomalies = aiInventoryService.detectAnomalies(lookbackDays);
        return ResponseEntity.ok(ApiResponse.success("AI stock anomaly scan completed", anomalies));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<InventoryAiDashboard>> dashboard() {
        InventoryAiDashboard dashboard = aiInventoryService.buildDashboard();
        return ResponseEntity.ok(ApiResponse.success("AI inventory dashboard generated", dashboard));
    }
}
