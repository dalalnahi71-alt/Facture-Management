# Facture Management Platform

A microservices-based invoice management platform developed with Java 21 and Spring Boot. The project aims to manage clients, invoices, and payments through independent services connected by an API Gateway.

## Architecture

The application follows a microservices architecture composed of four modules:

- **API Gateway:** Entry point for routing requests to the different microservices.
- **Client Service:** Manages client information and operations.
- **Invoice Service:** Handles invoice management, invoice details, and PDF generation.
- **Payment Service:** Handles payment-related operations.

## Repository Structure

```text
Facture-Management/
│
├── api-gateway/
│   └── src/
│       ├── main/
│       │   ├── java/
│       │   └── resources/
│       └── test/
│
├── service-client/
│   └── src/
│       ├── main/
│       │   ├── java/
│       │   │   └── controller/
│       │   │   └── entity/
│       │   │   └── repository/
│       │   │   └── service/
│       │   └── resources/
│       └── test/
│
├── service-factures/
│   └── src/
│       ├── main/
│       │   ├── java/
│       │   │   └── controller/
│       │   │   └── dto/
│       │   │   └── entity/
│       │   │   └── repository/
│       │   │   └── service/
│       │   └── resources/
│       └── test/
│
├── service-paiements/
│   └── src/
│       ├── main/
│       │   ├── java/
│       │   │   └── controller/
│       │   │   └── dto/
│       │   │   └── entity/
│       │   │   └── repository/
│       │   │   └── service/
│       │   └── resources/
│       └── test/
│
├── .github/
├── .gitignore
└── README.md
```

Each microservice is an independent Maven project with its own `pom.xml`, source code, configuration, and tests.

## Technologies

- Java 21
- Spring Boot
- Spring Cloud Gateway
- Spring Data JPA
- PostgreSQL
- Maven
- Git and GitHub

## Git Workflow

The project follows a branch-based workflow:

- `main`: Production branch. Direct pushes are prohibited.
- `develop`: Integration and pre-production branch. Direct pushes are prohibited.
- `feat/*`: New features.
- `fix/*`: Bug fixes.
- `docs/*`: Documentation updates.
- `ci/*`: Continuous integration changes.
- `chore/*`: Maintenance and configuration tasks.

All changes must be developed on a dedicated branch created from `develop` and submitted through a Pull Request targeting `develop`.

After review and approval, changes can be merged into `develop`. Once the integration branch is stable, a Pull Request from `develop` to `main` is used for production integration.

## Development

Each module can be built independently using its Maven Wrapper.

From the module directory, run:

```powershell
.\mvnw.cmd clean verify
```

The command compiles the application and runs its available tests.
