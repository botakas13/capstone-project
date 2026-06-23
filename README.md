# "ii" — E-Commerce Web Application

A lightweight, enterprise-ready online store application built from scratch using clean architecture
principles. This project completely avoids heavy ORM frameworks (like Hibernate/JPA) to showcase
core Java capabilities, pure JDBC connectivity, and manual thread-safe resource management.

## 🛠️ Tech Stack & Architecture

- **Language Level:** Java 21
- **Architecture Pattern:** Layered Architecture (`Controller` ➔ `Service` ➔ `DAO`)
- **Web Framework:** Spring MVC (configured manually via `WebConfig` & `AppInitializer`)
- **Database Connectivity:** Vanilla JDBC via `PreparedStatement` (SQL Injection protection) //пул
- **Template Engine:** Thymeleaf
- **Logging:** SLF4J / Logback

## 🚀 Key Features Implemented (Stage 1 MVP)

- **Custom Thread-Safe Connection Pool:** Built manually from scratch using `BlockingQueue`
- and the Singleton pattern to efficiently manage relational database connections without
- third-party libraries.
- **Enhanced Cryptographic Security:** High-performance password hashing using Java's modern
- `HexFormat` combined with the SHA-256 algorithm and a custom application-level salt string
- (`ii_store_secure_salt_2026`).
- **Complete Product CRUD Operations:** Full management of catalog items featuring optimized
- database pagination (`LIMIT` / `OFFSET`) and utilizing the *Builder Design Pattern* for entity creation.
- **Localization Foundation:** Complete database-level support for internationalization (i18n)
- with separate fields for English and Russian names/descriptions (`name_en`/`name_ru`).
