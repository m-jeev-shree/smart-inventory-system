# AI Inventory Features

This project includes a local AI-style analytics module that runs inside the
Spring Boot application. It does not require an external OpenAI key or cloud
ML service, so the project is easy to run for college demos, interviews, and
portfolio reviews.

## What the AI Module Does

| Feature | Endpoint | Purpose |
|---|---|---|
| Demand Forecast | `GET /api/ai/forecast/{productId}` | Predicts demand using recent stock-out history |
| Reorder Plan | `GET /api/ai/reorder-plan` | Ranks products that need replenishment |
| Anomaly Detection | `GET /api/ai/anomalies` | Finds unusually large stock movements |
| AI Dashboard | `GET /api/ai/dashboard` | Combines reorder risk and anomaly insights |

## Forecasting Logic

The forecast engine reviews recent `OUT` transactions for a product.

Formula:

```text
averageDailyDemand = total OUT quantity in lookback period / lookbackDays
projectedDemandDuringLeadTime = averageDailyDemand * leadTimeDays
daysUntilStockout = currentStock / averageDailyDemand
recommendedOrderQuantity =
    projected demand for lead time + safety stock + reorder threshold - current stock
```

Risk levels:

| Risk | Meaning |
|---|---|
| `CRITICAL` | Stock is already at/below threshold, or stockout is expected before supplier lead time |
| `WARNING` | Stock is close to lead-time risk |
| `HEALTHY` | Current stock can cover expected near-term demand |

## Anomaly Logic

The anomaly detector compares each recent transaction quantity with the normal
movement pattern.

```text
threshold = average movement + (1.5 * standard deviation)
```

Transactions above that threshold are returned as anomalies. This is useful for
spotting bulk orders, mistaken dispatch entries, sudden demand spikes, or
possible stock misuse.

## Example Requests

```bash
curl "http://localhost:8080/api/ai/forecast/4?lookbackDays=30&leadTimeDays=7"
curl "http://localhost:8080/api/ai/reorder-plan"
curl "http://localhost:8080/api/ai/anomalies?lookbackDays=30"
curl "http://localhost:8080/api/ai/dashboard"
```

## Example Forecast Response

```json
{
  "success": true,
  "message": "AI demand forecast generated",
  "data": {
    "productId": 4,
    "productName": "USB-C Hub 7-in-1",
    "sku": "HUB-001",
    "currentStock": 8,
    "reorderThreshold": 10,
    "lookbackDays": 30,
    "leadTimeDays": 7,
    "totalDemand": 7,
    "averageDailyDemand": 0.23,
    "projectedDemandDuringLeadTime": 1.63,
    "daysUntilStockout": 34.78,
    "recommendedReorderQuantity": 5,
    "riskLevel": "CRITICAL",
    "recommendation": "Place a purchase order for 5 units immediately..."
  }
}
```

## Why This Counts as AI

The module makes data-driven decisions from historical behavior instead of using
fixed low-stock rules only. It estimates future demand, scores risk, creates
recommendations, and detects abnormal transactions. The implementation is
intentionally transparent so evaluators can understand and explain every
decision.
