# SDLC Documentation — Smart Inventory Management System

## Overview

This document outlines the Software Development Life Cycle followed for this project, demonstrating understanding of enterprise development practices relevant to the IBM Associate System Engineer role.

---

## Phase 1 — Requirements Gathering

### Problem Statement
Businesses managing physical inventory using spreadsheets face challenges with real-time stock visibility, low-stock detection, and audit trails. A centralized REST API system addresses these gaps.

### Functional Requirements
| ID | Requirement |
|----|-------------|
| FR-01 | System shall allow CRUD operations on products |
| FR-02 | System shall support product categorization |
| FR-03 | System shall record every stock movement with a timestamp |
| FR-04 | System shall flag products whose stock falls at or below a configurable threshold |
| FR-05 | System shall provide a summary report with total stock value and health status |
| FR-06 | All list endpoints shall support pagination and sorting |

### Non-Functional Requirements
| ID | Requirement |
|----|-------------|
| NFR-01 | API response time < 500ms for standard CRUD operations |
| NFR-02 | All inputs must be validated; no raw exceptions exposed to clients |
| NFR-03 | All data changes must be atomic (transaction rollback on failure) |
| NFR-04 | Code must follow layered MVC architecture for maintainability |

---

## Phase 2 — System Design

### Architecture Decision: Layered MVC
Chose a layered Controller → Service → Repository architecture because:
- Separation of concerns — each layer has one responsibility
- Testability — service layer can be unit tested without a running database
- Scalability — layers can be evolved independently
- IBM delivery teams follow this pattern in enterprise Java projects

### Database Design Decisions
- Normalized to 3NF — categories in a separate table, referenced by FK
- Enum for TransactionType (IN/OUT) — prevents invalid data at the DB level
- Audit columns (created_at, updated_at) on all tables — required for enterprise audit trails
- ON DELETE CASCADE for transactions — deleting a product cleans up its history

### API Design Decisions
- RESTful conventions — nouns as resource paths, HTTP verbs for actions
- Standardized ApiResponse wrapper — consistent envelope for all responses
- Pagination on all list endpoints — prevents out-of-memory issues on large datasets
- Global exception handler — centralized, no duplicate try-catch blocks

---

## Phase 3 — Implementation

### Tools & Standards
- Java 17 (LTS) — enterprise standard; IBM internal tools use Java 17
- Spring Boot 3.x — industry-standard Java framework for enterprise REST APIs
- Maven — dependency and build management
- Lombok — reduces boilerplate (getters, setters, constructors)
- @Valid annotations — declarative input validation

### Code Quality Practices
- Meaningful comments on all public methods explaining WHY, not just WHAT
- Constants instead of magic numbers for threshold comparisons
- @Transactional on write methods — atomic operations
- @Transactional(readOnly=true) on read methods — database performance optimization
- Custom exception types — clear error semantics

---

## Phase 4 — Testing

### Testing Strategy
| Test Type | Tool | Coverage |
|-----------|------|----------|
| Unit Tests | JUnit 5 + Mockito | Service layer business logic |
| Integration Tests | Spring Boot Test | (future — full controller + DB tests) |
| API Tests | Postman collection | All endpoints manually verified |

### Test Cases Written
| Test | Expected Result |
|------|----------------|
| getProductById with valid ID | Returns product |
| getProductById with invalid ID | Throws ResourceNotFoundException (404) |
| createProduct with unique SKU | Saves and returns product |
| createProduct with duplicate SKU | Throws BusinessException (400) |
| recordTransaction IN | Stock quantity increases |
| recordTransaction OUT | Stock quantity decreases |
| recordTransaction OUT insufficient stock | Throws BusinessException, stock unchanged |
| isLowStock when stock == threshold | Returns true |
| isLowStock when stock > threshold | Returns false |

### Testing Methodology: AAA Pattern
Every test follows Arrange → Act → Assert:
- **Arrange** — set up mocks, test data
- **Act** — call the method under test
- **Assert** — verify the result or exception

---

## Phase 5 — Deployment Notes

### Local Development
- MySQL 8.x on localhost, credentials in application.properties
- Run with `mvn spring-boot:run`
- API available at http://localhost:8080/api

### Production Considerations (for future scope)
- Externalize credentials using environment variables or Spring Vault
- Add Spring Security for JWT-based authentication
- Enable HTTPS (TLS termination at load balancer)
- Configure connection pooling (HikariCP defaults in Spring Boot are reasonable)
- Add a /actuator/health endpoint for monitoring

---

## Skills Demonstrated

| Skill | Where Applied |
|-------|--------------|
| Java | All source files |
| Spring Boot / REST APIs | Controllers, Services |
| SQL / Database Design | MySQL schema, seed data, JPQL queries |
| SDLC | This document — requirements → design → code → tests |
| OOP | Model classes, service abstraction, inheritance |
| DBMS Concepts | Normalization, FKs, transactions, indexing |
| Unit Testing | ProductServiceTest.java — JUnit 5 + Mockito |
| Exception Handling | GlobalExceptionHandler.java |
| Design Patterns | MVC, Repository, DTO, Factory (ApiResponse) |
| Version Control | Git — meaningful commits, .gitignore |
