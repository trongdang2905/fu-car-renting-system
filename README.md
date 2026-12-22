# FU Car Renting System

[![Java CI with Maven](https://github.com/trongdang2905/fu-car-renting-system/actions/workflows/ci-application.yml/badge.svg)](https://github.com/trongdang2905/fu-car-renting-system/actions/workflows/ci-application.yml)
![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0-brightgreen)
![SQL Server](https://img.shields.io/badge/SQL%20Server-2022-red)
![Redis](https://img.shields.io/badge/Redis-cache-DC382D)

Car rental web application. Customers browse cars and book rentals; administrators manage the fleet, customers and rental transactions.

## Features

**Customer**
- Register and sign in
- Browse cars and view details with images and reviews
- Book a car for a date range, with protection against double booking
- View rental history

**Administrator**
- Dashboard overview
- Manage cars (create, update, delete)
- Manage customers
- Manage rental transactions and update their status

**Technical**
- Role-based access control with Spring Security
- Bookings are always tied to the signed-in customer; accounts created by an admin get a random temporary password; deleted (deactivated) customers can no longer sign in
- Redis caching for car details
- Layered architecture with service interfaces and implementations
- CI on GitHub Actions runs the full test suite on every push and pull request

## Tech stack

| Layer | Technology |
|---|---|
| Backend | Java 17, Spring Boot 4, Spring MVC, Spring Data JPA |
| Security | Spring Security |
| Database | Microsoft SQL Server |
| Cache | Redis |
| Frontend | Thymeleaf |
| Testing | JUnit 5, Mockito, Spring Data JPA tests, H2 |
| CI | GitHub Actions |

## Architecture

```
com.trongdang.fucarrentingsystem
├── config/                  Redis and app configuration
├── controller/              Customer-facing controllers
│   └── admin/               Admin controllers (/admin/**)
├── security/                Spring Security configuration
├── service/                 Service interfaces
│   └── implement/           Service implementations
├── repository/              Spring Data JPA repositories
├── entity/                  JPA entities: Car, CarRental, Customer, Review...
├── request/                 Request DTOs
└── response/                Response DTOs
```

## Getting started

**Requirements:** JDK 17+, SQL Server, Redis.

1. Create an empty database in SQL Server.
2. Set the environment variables:

   | Variable | Example |
   |---|---|
   | `sql_url` | `jdbc:sqlserver://localhost:1433;databaseName=FUCarRenting;encrypt=true;trustServerCertificate=true` |
   | `sql_username` | `sa` |
   | `sql_pass` | your SQL Server password |

3. Start Redis on `localhost:6379`, for example:
   ```bash
   docker run -d -p 6379:6379 redis
   ```
4. Run:
   ```bash
   ./mvnw spring-boot:run
   ```
   Open http://localhost:8080. Tables are created automatically on first start.

### Upgrading an existing database

Before this fix, every customer was saved with `is_active = 0` because Lombok's `@Builder` ignored the field's default value. Login now rejects inactive customers, so run this once on an existing database:

```sql
UPDATE customer SET is_active = 1;
```

This should be safe: the admin customer list only showed active customers, so nobody could have deleted a customer from the admin page.

## Testing

```bash
./mvnw test
```

Tests use an in-memory H2 database, so no SQL Server or Redis is needed. They cover:

- `RentingServiceImplTest`: rental price, date validation and double-booking checks
- `CarRentingRepositoryTest`: the date-overlap query against a real database, including back-to-back and cancelled rentals
- `CarServiceImplTest`: Redis cache hits, misses and eviction, and soft delete rules
- `SecurityFixesTest`: bookings always use the signed-in customer; admin-created accounts get a random password; new customers start active and deactivated ones cannot sign in
