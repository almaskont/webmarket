# Webmarket
**E-Commerce REST API — Backend Portfolio Project**

![Spring Boot 4.0.3](https://img.shields.io/badge/Spring%20Boot-4.0.3-brightgreen)
![Java 17](https://img.shields.io/badge/Java-17-orange)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-blue)
![JWT](https://img.shields.io/badge/Auth-JWT-yellow)
![Spring Security](https://img.shields.io/badge/Spring%20Security-6-green)
![Lombok](https://img.shields.io/badge/Lombok-red)

---

## Project Summary

A production-oriented e-commerce backend built with Spring Boot 4, covering the full buyer/seller lifecycle: authentication, product catalog, shopping cart, transactional checkout, and a tiered admin/supplier/user permission model. Built to demonstrate real-world backend engineering patterns, not just CRUD.

---

## What This Project Demonstrates

### Security & Auth
- Stateless JWT authentication with HMAC-SHA signing; custom `JwtAuthFilter` wired before Spring's auth filter chain
- Role-based access control (RBAC) for 3 roles — **ADMIN, SUPPLIER, USER** — enforced via `SecurityConfig` + Spring Security
- BCrypt password hashing (strength 12), duplicate account detection, 24-hour token expiry

### API Design
- 20+ RESTful endpoints across 6 controllers, following correct HTTP semantics (`201 Created`, `204 No Content`, `409 Conflict`)
- Clean DTO layer (10 Java records) separating API contracts from JPA entities
- Bean validation (`@NotBlank`, `@Positive`, `@Min`) with centralized `@RestControllerAdvice` error responses

### Data Modeling & JPA
- **Snapshot pricing**: `OrderItem` stores `priceAtPurchase` and `productNameSnapshot` so order history is immutable regardless of future product edits
- **Denormalized `orderCount`** on `Product` for O(1) popular-product queries — no `COUNT(*)` aggregate at read time
- Selective `@ManyToOne` usage: `OrderItem→Order` carries cascade; `CartItem` uses plain `Long` FKs to prevent Hibernate eager-loading
- `@UniqueConstraint(user_id, product_id)` on `cart_items` enforced at the database level

### Transactional Integrity
- `@Transactional` checkout flow validates full stock availability before any mutation, preventing partial orders on concurrent requests
- Single transaction: batch product fetch (no N+1), stock decrement, `orderCount` increment, cart clear

### Layered Architecture
- Controller → Service → Repository → Entity; no business logic leaking into controllers
- Custom exceptions (`ResourceNotFoundException`, `InsufficientStockException`) with a unified JSON error envelope

---

## Feature Overview

| Feature | Details |
|---------|---------|
| Auth | JWT register/login, 3-role RBAC |
| Products | Full CRUD, search by name/category, popularity ranking |
| Cart | Add / update quantity / remove items, grand total |
| Checkout | Stock validation, snapshot pricing, atomic order creation |
| Orders | History (user), status updates (admin/supplier) |
| Admin | All orders visible, full status management |
| Supplier | Own product management, order status updates |

---

## Architecture Decisions

**Immutable order history via price snapshots**
Copying name and price into `OrderItem` at checkout time decouples financial records from the product catalog. A supplier changing their price or deleting a product won't corrupt past orders.

**Denormalized popularity counter**
`Product.orderCount` is incremented at checkout rather than computed with a `COUNT(*)` on `order_items`. This trades a small write overhead for constant-time popular product queries at any scale.

**Plain Long FKs on CartItem**
No `@ManyToOne` on `CartItem.productId` or `CartItem.userId` prevents Hibernate from eagerly joining users and products every time the cart is fetched. Joins are performed manually in the service layer only when needed.

**Stateless JWT, no sessions**
The API carries no server-side session state, making it horizontally scalable. Every request is self-contained, authenticated by signature verification alone.

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Framework | Spring Boot 4.0.3 |
| Language | Java 17 |
| Database | PostgreSQL |
| ORM | Spring Data JPA / Hibernate |
| Auth | JJWT 0.12.6 + Spring Security 6 |
| Validation | Jakarta Bean Validation |
| Utilities | Lombok |

---

## Project Structure

```
src/main/java/kz/webmarket/
├── config/          SecurityConfig (CORS, filter chain, RBAC rules)
├── controller/      6 controllers — Auth, Product, Cart, Order, Admin, Supplier
├── dto/             10 Java record DTOs (request/response separation)
├── exception/       GlobalExceptionHandler, ResourceNotFoundException, InsufficientStockException
├── model/           User, Product, CartItem, Order, OrderItem, Role, OrderStatus
├── repository/      5 JpaRepository interfaces with derived queries
├── security/        JwtAuthFilter
└── service/         AuthService, JwtService, ProductService, CartService, OrderService
```

---

## API Reference

### Auth — `/api/auth`
| Method | Path | Auth | Notes |
|--------|------|------|-------|
| POST | `/register` | Public | Returns JWT on success |
| POST | `/login` | Public | Returns JWT on success |

### Products — `/api/products`
| Method | Path | Auth | Notes |
|--------|------|------|-------|
| GET | `/` | Public | Supports `search`, `category` query params |
| GET | `/popular` | Public | Sorted by `orderCount` desc |
| GET | `/{id}` | Public | |
| POST | `/` | SUPPLIER, ADMIN | Create product |
| PUT | `/{id}` | SUPPLIER, ADMIN | Update product |
| DELETE | `/{id}` | ADMIN | |

### Cart — `/api/cart`
| Method | Path | Auth | Notes |
|--------|------|------|-------|
| GET | `/` | USER | Returns items + grand total |
| POST | `/` | USER | Add item or increment quantity |
| PUT | `/{productId}` | USER | Set quantity |
| DELETE | `/{productId}` | USER | Remove item |

### Orders — `/api/orders`
| Method | Path | Auth | Notes |
|--------|------|------|-------|
| POST | `/checkout` | USER | Validates stock, creates order |
| GET | `/` | USER | Current user's order history |
| GET | `/{id}` | USER | Order detail with items |

### Admin — `/api/admin`
| Method | Path | Auth | Notes |
|--------|------|------|-------|
| GET | `/orders` | ADMIN | All orders |
| PUT | `/orders/{id}/status` | ADMIN | Update order status |

### Supplier — `/api/supplier`
| Method | Path | Auth | Notes |
|--------|------|------|-------|
| GET | `/products` | SUPPLIER | Own products |
| PUT | `/orders/{id}/status` | SUPPLIER | Update order status |

---

## Running Locally

**Prerequisites:** Java 17, Maven, PostgreSQL

| Variable | Description |
|----------|-------------|
| `DB_URL` | JDBC URL, e.g. `jdbc:postgresql://localhost:5432/webmarket` |
| `DB_USER` | Database username |
| `DB_PASSWORD` | Database password |
| `JWT_SECRET` | HMAC-SHA signing key (min 32 chars) |

```bash
mvn spring-boot:run
```

Schema is auto-created on first run via `spring.jpa.hibernate.ddl-auto=update`.
