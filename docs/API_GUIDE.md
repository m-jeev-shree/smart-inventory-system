# API Testing Guide

Quick reference for testing the Smart Inventory System API using curl or Postman.

Base URL: `http://localhost:8080`

---

## Categories

### Create a category
```bash
curl -X POST http://localhost:8080/api/categories \
  -H "Content-Type: application/json" \
  -d '{"name": "Electronics", "description": "Electronic devices"}'
```

### Get all categories
```bash
curl http://localhost:8080/api/categories
```

---

## Products

### Create a product
```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Wireless Keyboard",
    "description": "USB and Bluetooth keyboard",
    "sku": "WKB-001",
    "price": 1299.99,
    "stockQuantity": 50,
    "reorderThreshold": 10,
    "category": {"id": 1}
  }'
```

### Get all products (paginated)
```bash
curl "http://localhost:8080/api/products?page=0&size=5&sortBy=name&sortDir=asc"
```

### Search products
```bash
curl "http://localhost:8080/api/products/search?name=keyboard"
```

### Get low-stock items
```bash
curl http://localhost:8080/api/products/low-stock
```

---

## Stock Transactions

### Restock (IN)
```bash
curl -X POST http://localhost:8080/api/products/1/transactions \
  -H "Content-Type: application/json" \
  -d '{"transactionType": "IN", "quantity": 25, "notes": "Supplier delivery"}'
```

### Dispatch / Sale (OUT)
```bash
curl -X POST http://localhost:8080/api/products/1/transactions \
  -H "Content-Type: application/json" \
  -d '{"transactionType": "OUT", "quantity": 5, "notes": "Customer order #1042"}'
```

---

## Reports

### Inventory summary
```bash
curl http://localhost:8080/api/reports/summary
```

**Sample response:**
```json
{
  "success": true,
  "message": "Inventory summary generated",
  "data": {
    "totalProducts": 10,
    "lowStockItems": 2,
    "totalInventoryValue": 584970.0,
    "healthStatus": "WARNING"
  }
}
```

---

## AI Analytics

### Forecast demand for one product
```bash
curl "http://localhost:8080/api/ai/forecast/4?lookbackDays=30&leadTimeDays=7"
```

### Generate reorder plan
```bash
curl "http://localhost:8080/api/ai/reorder-plan?lookbackDays=30&leadTimeDays=7"
```

### Detect stock anomalies
```bash
curl "http://localhost:8080/api/ai/anomalies?lookbackDays=30"
```

### AI dashboard
```bash
curl http://localhost:8080/api/ai/dashboard
```

**Sample AI forecast response:**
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
    "totalDemand": 12,
    "averageDailyDemand": 0.4,
    "projectedDemandDuringLeadTime": 2.8,
    "daysUntilStockout": 20.0,
    "recommendedReorderQuantity": 6,
    "riskLevel": "CRITICAL",
    "recommendation": "Place a purchase order for 6 units immediately."
  }
}
```

---

## Error Response Examples

### 404 — Resource not found
```json
{
  "success": false,
  "message": "Product not found with ID: 99",
  "data": null
}
```

### 400 — Business rule violation
```json
{
  "success": false,
  "message": "Insufficient stock. Available: 5, Requested: 20",
  "data": null
}
```

### 400 — Validation error
```json
{
  "success": false,
  "message": "Validation failed",
  "data": {
    "name": "Product name is required",
    "price": "Price must be greater than 0"
  }
}
```
