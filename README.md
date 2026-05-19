# Smart Inventory Management System using AI

> An enterprise-style inventory management REST API built with Java, Spring Boot, MySQL, and a local AI analytics engine for demand forecasting, reorder planning, stock risk scoring, and anomaly detection.

---

## Table of Contents

- [Project Overview](#project-overview)
- [Tech Stack](#tech-stack)
- [System Architecture](#system-architecture)
- [Features](#features)
- [AI Features](#ai-features)
- [API Endpoints](#api-endpoints)
- [Database Schema](#database-schema)
- [Setup & Installation](#setup--installation)
- [Running the Application](#running-the-application)
- [Testing](#testing)
- [Project Structure](#project-structure)
- [SDLC Documentation](#sdlc-documentation)

---

## Project Overview

The Smart Inventory Management System is an enterprise-grade REST API application that enables businesses to manage product inventory, track stock levels, receive low-stock alerts, generate inventory reports, and use AI-style analytics to predict replenishment needs.

**Why this project?**  
This project simulates a real-world enterprise delivery scenario — the kind of application built and maintained in IBM Consulting Client Innovation Centers. It covers database design, REST API development, service-layer business logic, input validation, and exception handling — all core skills for an Associate System Engineer role.

**Key highlights:**
- Follows layered MVC architecture (Controller → Service → Repository → DB)
- Full CRUD operations with proper HTTP status codes
- Input validation and centralized exception handling
- Pagination and sorting support
- Low-stock alert system with threshold configuration
- AI demand forecasting based on stock-out transaction history
- AI reorder recommendations with priority levels
- AI anomaly detection for unusual stock movements
- Audit trail (createdAt / updatedAt timestamps on all records)
- MySQL database with normalized schema
- Unit tests with JUnit 5 and Mockito
- Postman collection included for API testing

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.x |
| ORM | Spring Data JPA / Hibernate |
| Database | MySQL 8.x |
| Build Tool | Maven |
| Testing | JUnit 5, Mockito |
| API Testing | Postman |
| Version Control | Git |
| AI Module | Local statistical forecasting and anomaly scoring |

---

## System Architecture

```
Client (Postman / Frontend)
        │
        ▼
┌─────────────────────┐
│   REST Controller    │  ← HTTP Request/Response, input validation
└─────────┬───────────┘
          │
          ▼
┌─────────────────────┐
│    Service Layer     │  ← Business logic, rules, alerts
└─────────┬───────────┘
          │
          ▼
┌─────────────────────┐
│   AI Analytics      │  ← Forecasting, reorder scoring, anomalies
└─────────┬───────────┘
          │
          ▼
┌─────────────────────┐
│  Repository (JPA)   │  ← Database queries via Spring Data
└─────────┬───────────┘
          │
          ▼
┌─────────────────────┐
│     MySQL DB        │  ← Products, Categories, Transactions
└─────────────────────┘
```

---

## Features

### Core Features
- **Product Management** — Add, update, delete, and retrieve products
- **Category Management** — Organize products by category
- **Stock Transactions** — Record stock-in (purchase) and stock-out (sale/usage) transactions
- **Low Stock Alerts** — Automatically flag products below their defined reorder threshold
- **Inventory Report** — Get a summary of total products, total stock value, and low-stock items
- **Search & Filter** — Search products by name, filter by category, sort by price or stock quantity
- **Pagination** — All list endpoints support page + size parameters

### AI Features
- **Demand Forecasting** — Calculates average daily demand from recent `OUT` transactions
- **Stockout Prediction** — Estimates how many days stock will last
- **Smart Reorder Quantity** — Suggests purchase quantity using lead time and safety stock
- **Priority Reorder Plan** — Sorts products by `CRITICAL`, `WARNING`, and `HEALTHY` risk
- **Anomaly Detection** — Flags unusually large stock movements using standard deviation scoring
- **AI Dashboard** — Gives a combined view of critical products, reorder count, stockout days, and anomalies

### Enterprise Patterns Used
- **DTO Pattern** — Request/Response DTOs to decouple API layer from entity model
- **Global Exception Handler** — Centralized error handling with consistent error response format
- **Service Abstraction** — Business logic isolated in service layer, testable independently
- **Repository Pattern** — Spring Data JPA repositories with custom query methods
- **Audit Fields** — All entities have `createdAt` and `updatedAt` auto-managed by JPA

---

## API Endpoints

### Products

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/products` | Get all products (paginated) |
| GET | `/api/products/{id}` | Get product by ID |
| GET | `/api/products/search?name=` | Search products by name |
| GET | `/api/products/category/{categoryId}` | Get products by category |
| GET | `/api/products/low-stock` | Get all low-stock products |
| POST | `/api/products` | Create a new product |
| PUT | `/api/products/{id}` | Update product details |
| DELETE | `/api/products/{id}` | Delete a product |

### Categories

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/categories` | Get all categories |
| GET | `/api/categories/{id}` | Get category by ID |
| POST | `/api/categories` | Create a category |
| PUT | `/api/categories/{id}` | Update a category |
| DELETE | `/api/categories/{id}` | Delete a category |

### Stock Transactions

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/transactions` | Get all transactions (paginated) |
| GET | `/api/transactions/product/{productId}` | Get transactions for a product |
| POST | `/api/transactions` | Record a stock transaction (IN or OUT) |

### Reports

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/reports/summary` | Get inventory summary report |

### AI Analytics

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/ai/forecast/{productId}` | Forecast demand and reorder quantity for one product |
| GET | `/api/ai/reorder-plan` | Get prioritized AI reorder recommendations |
| GET | `/api/ai/anomalies` | Detect unusual stock transactions |
| GET | `/api/ai/dashboard` | Get AI inventory health dashboard |

Example:

```bash
curl "http://localhost:8080/api/ai/forecast/4?lookbackDays=30&leadTimeDays=7"
```

More details are available in [`docs/AI_FEATURES.md`](docs/AI_FEATURES.md).

### Sample Request — Create Product

```json
POST /api/products
Content-Type: application/json

{
  "name": "Wireless Keyboard",
  "description": "USB and Bluetooth compatible keyboard",
  "sku": "WKB-001",
  "categoryId": 1,
  "price": 1299.99,
  "stockQuantity": 50,
  "reorderThreshold": 10
}
```

### Sample Response

```json
{
  "success": true,
  "message": "Product created successfully",
  "data": {
    "id": 1,
    "name": "Wireless Keyboard",
    "sku": "WKB-001",
    "price": 1299.99,
    "stockQuantity": 50,
    "reorderThreshold": 10,
    "isLowStock": false,
    "categoryName": "Electronics",
    "createdAt": "2026-01-15T10:30:00"
  }
}
```

---

## Database Schema

```sql
-- Categories table
CREATE TABLE categories (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255),
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Products table
CREATE TABLE products (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    name              VARCHAR(200) NOT NULL,
    description       TEXT,
    sku               VARCHAR(50) NOT NULL UNIQUE,
    price             DECIMAL(10,2) NOT NULL,
    stock_quantity    INT NOT NULL DEFAULT 0,
    reorder_threshold INT NOT NULL DEFAULT 5,
    category_id       BIGINT,
    created_at        DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at        DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL
);

-- Stock transactions table
CREATE TABLE stock_transactions (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id       BIGINT NOT NULL,
    transaction_type ENUM('IN', 'OUT') NOT NULL,
    quantity         INT NOT NULL,
    notes            VARCHAR(255),
    created_at       DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);
```

---

## Setup & Installation

### Prerequisites

- Java 17 or higher
- Maven 3.8+
- MySQL 8.x
- Git

### Step 1 — Clone the Repository

```bash
git clone https://github.com/m-jeev-shree/smart-inventory-system.git
cd smart-inventory-system
```

### Step 2 — Configure MySQL

Create the database:

```sql
CREATE DATABASE smart_inventory;
CREATE USER 'inventory_user'@'localhost' IDENTIFIED BY 'yourpassword';
GRANT ALL PRIVILEGES ON smart_inventory.* TO 'inventory_user'@'localhost';
FLUSH PRIVILEGES;
```

### Step 3 — Configure Application Properties

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/smart_inventory
spring.datasource.username=inventory_user
spring.datasource.password=yourpassword
```

### Step 4 — Build the Project

```bash
mvn clean install
```

---

## Running the Application

```bash
mvn spring-boot:run
```

The API will be available at: `http://localhost:8080`

To seed initial data:

```bash
mysql -u inventory_user -p smart_inventory < scripts/seed_data.sql
```

---

## Testing

Run all unit tests:

```bash
mvn test
```

Run a specific test class:

```bash
mvn test -Dtest=ProductServiceTest
```

---

## Project Structure

```
SmartInventorySystem/
├── src/
│   ├── main/
│   │   ├── java/com/jeevitha/inventory/
│   │   │   ├── controller/
│   │   │   │   ├── ProductController.java
│   │   │   │   ├── CategoryController.java
│   │   │   │   ├── TransactionController.java
│   │   │   │   └── ReportController.java
│   │   │   ├── model/
│   │   │   │   ├── Product.java
│   │   │   │   ├── Category.java
│   │   │   │   └── StockTransaction.java
│   │   │   ├── service/
│   │   │   │   ├── ProductService.java
│   │   │   │   ├── CategoryService.java
│   │   │   │   └── TransactionService.java
│   │   │   ├── repository/
│   │   │   │   ├── ProductRepository.java
│   │   │   │   ├── CategoryRepository.java
│   │   │   │   └── TransactionRepository.java
│   │   │   └── config/
│   │   │       ├── ApiResponse.java
│   │   │       └── GlobalExceptionHandler.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/jeevitha/inventory/
│           └── ProductServiceTest.java
├── docs/
│   ├── SDLC.md
│   └── API_GUIDE.md
├── scripts/
│   └── seed_data.sql
├── pom.xml
└── README.md
```

---

## SDLC Documentation

See [`docs/SDLC.md`](docs/SDLC.md) for the full software development lifecycle documentation including:
- Requirements gathering
- System design decisions
- Implementation approach
- Testing strategy
- Deployment notes

---

## Author

**M Jeevitha Shree**  
B.Tech Computer Science (Blockchain Specialization)  
Presidency University, Bengaluru — 2026  
GitHub: [github.com/m-jeev-shree](https://github.com/m-jeev-shree)
