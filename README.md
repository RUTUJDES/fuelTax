# Fuel Tax Calculator

## Project Overview
A small Spring Boot service that stores tax jurisdiction data and calculates fuel tax amounts. The service exposes REST endpoints to query jurisdictions and compute tax for a given jurisdiction, date and fuel volume.

## Tech Stack
- Java 17
- Spring Boot 3.x
- Maven 3.8+
- Querydsl 5.0.0
- Flyway (for DB migrations)
- PostgreSQL (production), H2 (tests / local)

## Prerequisites
- JDK 17 (set `JAVA_HOME`)
- Maven 3.8 or newer
- Optional: PostgreSQL for running in production mode
- IntelliJ IDEA (if used): enable Annotation Processors (required for Querydsl generation)

## Setup Instructions

Place this file as `README.md` in the project root.

How to build the project
- Clean and compile (also runs Querydsl annotation processing):
    - `mvn -U clean package`

How to run the application
- Run with Maven:
    - `mvn spring-boot:run`
- Or run the packaged JAR:
    - `java -jar target/fuel-0.0.1-SNAPSHOT.jar`

How to run tests
- Unit and integration tests:
    - `mvn test`

Database configuration steps
- Default dev/test profile uses H2 in-memory DB.
- For PostgreSQL (example):
    - Set environment variables or edit `src/main/resources/application-prod.yml`:
        - `SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/fueldb`
        - `SPRING_DATASOURCE_USERNAME=youruser`
        - `SPRING_DATASOURCE_PASSWORD=yourpassword`
        - `SPRING_PROFILES_ACTIVE=prod`
- Flyway runs on startup and applies scripts from `src/main/resources/db/migration`.
- Ensure the DB user has rights to create the schema or adjust Flyway configs.

Annotation processing (Querydsl)
- If using IntelliJ: Settings → Build, Execution, Deployment → Compiler → Annotation Processors → Enable annotation processing.
- After enabling, reimport the Maven project and run `mvn -U clean compile` to generate Querydsl `Q`-classes under `target/generated-sources/`.

## API Documentation

Base URL: `http://localhost:8080`

1. List jurisdictions (paged)
- GET `/api/tax-jurisdictions`
- Example:
    - `curl "http://localhost:8080/api/tax-jurisdictions?page=0&size=20"`

2. Get active jurisdiction by code and date
- GET `/api/tax-jurisdictions/{code}?date=YYYY-MM-DD`
- Example:
    - `curl "http://localhost:8080/api/tax-jurisdictions/US-CA?date=2025-01-01"`

3. Calculate tax
- POST `/api/calc`
- Body (JSON):
    - `{"jurisdictionCode":"US-CA","fuelVolume":100.0,"date":"2025-01-01"}`
- Example:
    - `curl -X POST -H "Content-Type: application/json" -d '{"jurisdictionCode":"US-CA","fuelVolume":100,"date":"2025-01-01"}' http://localhost:8080/api/calc`

Note: Confirm actual endpoint paths and payloads against controller classes in `src/main/java`.

## Design Decisions
- Querydsl is used for type-safe dynamic queries and is integrated via Maven annotation processing.
- JPA / Spring Data for repository abstraction with a small custom repository implementation for domain-specific queries.
- Flyway manages database schema migrations.
- H2 for tests to keep CI simple and fast; PostgreSQL recommended for production.

## Testing / Verification
- Run `mvn test`. Unit tests should run against H2.
- Verify Querydsl `Q`-classes exist after compilation:
    - `target/generated-sources/` should contain generated sources (e.g. `QTaxJurisdiction`).
- Start the app and exercise endpoints with `curl` or Postman to validate behavior.
- Check Flyway logs at startup to confirm migrations applied.

## Assumptions
- Entities such as `TaxJurisdiction` are properly annotated with JPA annotations and expose getters/fields used by Querydsl (e.g. `code`, `effectiveDate`, `baseRate`).
- Maven is the chosen build tool in the repository.
- Environment-specific application properties are provided for production deployments.

## Troubleshooting
- Missing `Q`-classes:
    - Ensure `com.querydsl:querydsl-jpa` and `com.querydsl:querydsl-apt` (with `jpa` classifier) are configured in `pom.xml` and that annotation processing is enabled.
    - Run `mvn -U clean compile`.
- Custom repository not picked up:
    - Confirm implementation class follows Spring Data naming conventions (or configure `@EnableJpaRepositories(repositoryImplementationPostfix="Impl")`) and is in a package scanned by Spring Boot.
