# school-management-backend

Modular REST API backend for a school management system built with Java 25 and Spring Boot 4.0.10, organized across 29 feature modules with shared `common` infrastructure.

## Tech Stack

* **Runtime & Framework:** Java 25, Spring Boot 4.0.10, Spring MVC, Spring Data JPA, Hibernate, Maven, Lombok
* **Security & Auth:** Spring Security, JWT, OAuth 2.0 / OAuth2 Client, Role-Based Access Control (RBAC)
* **Data & Caching:** MySQL, Redis, MongoDB
* **Integrations & Export:** OpenPDF (PDF generation), Apache POI (Excel/OOXML), ZXing (QR codes), Spring Mail
* **Deployment & Tooling:** Linux, Nginx, aaPanel, ngrok, Postman

## Project Structure

```text
src/
└── main/
    ├── java/com/school/backend/
    │   ├── common/          # audit, config, data, dto, exception, export, migration, web
    │   ├── <module>/        # 29 feature modules
    │   └── SchoolBackendApplication.java
    └── resources/
        ├── application.yml
        ├── application-dev.yml
        ├── application-prod.yml
        └── db/migration/
