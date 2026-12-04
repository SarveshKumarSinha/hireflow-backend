# HireFlow — Recruitment & Applicant Tracking System (ATS) Backend API

A production-grade RESTful recruitment backend built with **Java 17, Spring Boot 3, Spring Security (Stateless JWT + RBAC), Spring Data JPA, MySQL, and OpenAPI/Swagger**, engineered following an Agile Scrum workflow with Jira sprint tracking and GitHub Pull Request reviews.

---

## Key Engineering Highlights
- **Stateless JWT Authentication & RBAC:** Secures API routes using `BCryptPasswordEncoder`, custom `OncePerRequestFilter` (`JwtAuthenticationFilter`), and role-based access control (`RECRUITER` vs. `CANDIDATE`).
- **Relational Data Modeling:** Implements `@ManyToOne` foreign key relationships across `User`, `JobPosting`, and `JobApplication` entities with DTO decoupling (`ApplicationRequest`, `LoginRequest`, `AuthResponse`) and `@JsonProperty(access = WRITE_ONLY)` password protection.
- **Scalable Multi-Filter Search & Pagination:** Dynamic JPQL `@Query` with Spring Data `Pageable` supporting optional case-insensitive filtering by `title`, `location`, and `company`.
- **Centralized Error Handling:** `@RestControllerAdvice` (`GlobalExceptionHandler`) converting validation, duplicate (`409 Conflict`), bad request (`400`), and missing entity (`404`) exceptions into structured JSON responses.
- **Interactive API Docs & Automated Tests:** Live Swagger UI (`/swagger-ui.html`) with JWT Bearer authorization and isolated JUnit 5 + Mockito service unit tests.

---

## Tech Stack
- **Language & Framework:** Java 17, Spring Boot 3, Spring Web, Spring Security, Spring Data JPA (Hibernate)
- **Database:** MySQL 8
- **Security:** JJWT (`0.12.6`), BCrypt
- **Documentation & Testing:** SpringDoc OpenAPI (Swagger UI), JUnit 5, Mockito
- **DevOps & Workflow:** Docker (Multi-stage build), Git/GitHub PRs, Jira Scrum

---

## API Endpoints Overview

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/users/register` | Public | Register a `CANDIDATE` or `RECRUITER` (`201 Created`) |
| `POST` | `/api/auth/login` | Public | Authenticate credentials & receive signed JWT (`200 OK`) |
| `GET` | `/api/jobs` | Public | Paginated, sorted & multi-filter job search (`200 OK`) |
| `GET` | `/api/jobs/{id}` | Public | Fetch single job posting details (`200 OK` / `404`) |
| `POST` | `/api/jobs` | `RECRUITER` | Create a new job posting (`201 Created`) |
| `PUT` | `/api/jobs/{id}` | `RECRUITER` | Update an existing job posting (`200 OK`) |
| `DELETE` | `/api/jobs/{id}` | `RECRUITER` | Delete a job posting (`204 No Content`) |
| `POST` | `/api/applications` | `CANDIDATE` | Submit a job application (`201 Created` / `409 Conflict`) |
| `GET` | `/api/applications/candidate/{id}` | Authenticated | View all applications submitted by a candidate |
| `GET` | `/api/applications/job/{id}` | Authenticated | View all applications received for a specific job |
| `PATCH` | `/api/applications/{id}/status` | `RECRUITER` | Update hiring stage (`APPLIED`, `SHORTLISTED`, `REJECTED`, `HIRED`) |

---

## Running Locally
1. Ensure **MySQL 8** is running locally on port `3306`.
2. Configure environment variables (or use local defaults in `src/main/resources/application.properties`):
   ```bash
   export DB_URL=jdbc:mysql://localhost:3306/hireflow_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true
   export DB_USERNAME=root
   export DB_PASSWORD=your_mysql_password
   export JWT_SECRET=Your256BitSecretSigningKeyHere
   ```
3. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```
4. Open interactive Swagger documentation at: **`http://localhost:8080/swagger-ui.html`**
# Java-project
Production-ready Job Portal REST API built with Java, Spring Boot, Spring Security (JWT), and PostgreSQL.
