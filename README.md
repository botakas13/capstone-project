# "ii" — E-Commerce Web Application

A lightweight, enterprise-ready online store application built from scratch using clean architecture principles. 
This project completely avoids heavy ORMs (like Hibernate/JPA) to showcase core Java capabilities, pure JDBC connectivity, 
and manual thread-safe resource management.

## 🛠️ Tech Stack & Architecture

- **Language Level:** Java 21 (with experimental bytecode support)
- **Architecture Pattern:** Layered Architecture (`Controller` ➔ `Service` ➔ `DAO`)
- **Web Framework:** Spring MVC (configured manually via Java Config)
- **Database Connectivity:** Vanilla JDBC via `PreparedStatement` (SQL Injection protection)
- **Template Engine:** Thymeleaf
- **Unit Testing:** JUnit 5 & Mockito (including `mockStatic` environment emulation)
- **Code Coverage:** JaCoCo Maven Plugin
- **Logging:** SLF4J / Logback

## 🚀 Key Features Implemented

- **Custom Thread-Safe Connection Pool:** Built manually from scratch using `BlockingQueue` and the Singleton pattern 
- to efficiently manage relational database connections without third-party frameworks.
- **Enhanced Cryptographic Security:** Implemented robust and industry-standard password encoding leveraging Spring Security's
- `PasswordEncoder` framework (such as `BCryptPasswordEncoder`) to ensure advanced cryptographic protection and safe, 
- encrypted credential storage in the database.
- **Complete Product CRUD Operations:** Full management of catalog items featuring optimized database pagination
- (`LIMIT` / `OFFSET`) and utilizing the *Builder Design Pattern* for entity creation.
- **Data Validation Framework:** Strict data validation on the service and controller layers using custom regular 
- expressions (`Regex`) for critical input tracking (e.g., international telephone formats and credit card sequences).
- **Localization Foundation:** Complete template-level and database-level support for internationalization (i18n)
- supporting English and Russian locales dynamically.

## 🧪 Testing & Code Quality Assurance

- **Robust Component Isolation:** 100% of the DAO layer is covered by comprehensive unit tests. Every JDBC interaction,
- batch execution, and transaction lifecycle is verified using Mockito stubs.
- **Transaction & Rollback Verification:** Tests explicitly validate transactional atomicity, ensuring database
- rollbacks initiate correctly upon pipeline failures and resources always return to the custom connection pool.
- **Verified Code Coverage:** Integrated with the **JaCoCo** plugin to enforce a strict quality threshold,
- achieving >53% total project code coverage** (>82% instructions covered inside the core DAO packages), 
- easily exceeding standard MVP requirements.
