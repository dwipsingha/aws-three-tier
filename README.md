

# AWS Three-Tier Student Management Application

A Java Spring Boot REST API application developed as a practical learning project to build, test, containerize, and eventually deploy a three-tier application on Amazon Web Services (AWS).

The project is being developed incrementally, starting with local application development and database integration before moving towards AWS infrastructure and deployment.

## Architecture

**Current development architecture**


```text
        API Client
            |
            v
   Spring Boot Application
            |
            v
      MySQL Database
     (Docker Container)
```

GitHub Actions independently builds the project and runs automated tests whenever code is pushed to the `main` branch or a pull request is created.

**Planned AWS architecture**

The next stages will introduce AWS networking, managed database services, application deployment, load balancing, and monitoring.

## Technology Stack

| Component | Technology |
|---|---|
| Language | Java 25 |
| Framework | Spring Boot 4.2.1 |
| Build Tool | Maven |
| Persistence | Spring Data JPA / Hibernate |
| Database | MySQL 8.4 |
| Database Container | Docker Compose |
| Test Database | H2 |
| CSV Processing | Apache Commons CSV |
| Testing | JUnit 5 and Mockito |
| CI | GitHub Actions |
| Version Control | Git and GitHub |

## Features

- Student CRUD REST APIs.
- Input validation for student records.
- Duplicate email protection.
- Case-insensitive duplicate email detection.
- CSV bulk student import.
- CSV import validation and error reporting.
- Downloadable CSV error reports.
- Pagination and sorting.
- MySQL database persistence.
- Database-level unique and check constraints.
- Unit tests and REST API integration tests.
- Automated build and test workflow using GitHub Actions.

## Project Structure
```text
aws-three-tier/
├── .github/
│   └── workflows/
│       └── maven-ci.yml
├── src/
│   ├── main/
│   │   ├── java/com/learning/awsthreetier/
│   │   │   ├── csv/
│   │   │   │   ├── StudentCsvData.java
│   │   │   │   └── StudentCsvReader.java
│   │   │   ├── dto/
│   │   │   │   └── StudentPageResponse.java
│   │   │   ├── exception/
│   │   │   │   ├── DuplicateStudentEmailException.java
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   └── StudentNotFoundException.java
│   │   │   ├── report/
│   │   │   │   └── StudentImportError.java
│   │   │   ├── repository/
│   │   │   │   └── StudentRepository.java
│   │   │   ├── service/
│   │   │   │   ├── StudentImportService.java
│   │   │   │   └── StudentService.java
│   │   │   ├── AwsThreeTierApplication.java
│   │   │   ├── HelloController.java
│   │   │   ├── Student.java
│   │   │   ├── StudentController.java
│   │   │   └── StudentImportResponse.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       ├── java/
│       └── resources/
│           └── application-test.properties
├── .env.example
├── .gitignore
├── docker-compose.yml
├── pom.xml
├── mvnw
├── students.csv
└── README.md
```

## Prerequisites

- Java 25
- Docker Desktop
- Git
- macOS, Linux, or another environment supporting the Maven wrapper and Docker Compose

## Local Setup

### 1. Clone the repository

```bash
git clone https://github.com/dwipsingha/aws-three-tier.git
cd aws-three-tier
```

### 2. Configure environment variables

Create the local environment file:

```bash
cp .env.example .env
```

Update `.env` with your own MySQL database credentials.

**Important:** Never commit `.env` or expose database credentials publicly.

### 3. Start MySQL

```bash
docker compose up -d
```

Check the container:

```bash
docker compose ps
```

### 4. Start the Spring Boot application

Load the environment variables and start the application:

```bash
set -a
source .env
set +a
./mvnw spring-boot:run
```

The application will be available at:

`http://localhost:8080`

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/students` | Create a student |
| GET | `/api/students` | Retrieve students |
| GET | `/api/students/{id}` | Retrieve a student by ID |
| PUT | `/api/students/{id}` | Update a student |
| DELETE | `/api/students/{id}` | Delete a student |
| POST | `/api/students/import` | Import students through CSV |
| GET | `/api/students/import/errors/{reportId}` | Download CSV import error report |

### Pagination and Sorting

The student listing endpoint supports pagination and sorting.

Example:

```http
GET /api/students?page=0&size=10&sortBy=name&direction=asc
```

Supported sorting fields:

- `id`
- `name`
- `email`
- `course`

Supported directions: `asc` and `desc`.

Page numbering starts from `0`. Page size must be between 1 and 100.

## Automated Testing

Run the complete test suite:

```bash
./mvnw clean test -Dspring.profiles.active=test
```

The test suite covers:

- Student service business logic.
- CSV import service validation.
- REST API CRUD operations.
- API input validation and error handling.
- CSV import and error report generation.
- Pagination and sorting.

**Latest verified local test result:** 35 tests passed, with no failures or errors.

## Continuous Integration

GitHub Actions is configured to execute the Maven build and automated tests on:

- Pushes to the `main` branch.
- Pull requests targeting the `main` branch.

Workflow file:

```text
.github/workflows/maven-ci.yml
```

[View GitHub Actions workflow](https://github.com/dwipsingha/aws-three-tier/actions)

## Project Roadmap

### Completed

- [x] Spring Boot application setup.
- [x] Student REST API development.
- [x] MySQL integration using Docker Compose.
- [x] Student CRUD operations.
- [x] Input validation and exception handling.
- [x] Duplicate email protection.
- [x] CSV bulk import and error reporting.
- [x] Pagination and sorting.
- [x] Database constraints and persistence verification.
- [x] Unit and integration testing (35 tests).
- [x] GitHub repository setup.
- [x] GitHub Actions CI workflow.

### Upcoming

- [ ] Dockerize the Spring Boot application.
- [ ] Create a multi-container local application environment.
- [ ] AWS VPC and networking configuration.
- [ ] Amazon RDS database deployment.
- [ ] Deploy the Spring Boot application on AWS.
- [ ] Configure load balancing and application scaling.
- [ ] Implement monitoring, logging, and security.
- [ ] Develop a complete CI/CD deployment pipeline.

## Security Considerations

- Database credentials are managed through environment variables.
- `.env` is excluded from version control.
- `.env.example` provides a configuration template without real credentials.
- Database-level constraints help protect data integrity.
- Production deployment will introduce appropriate AWS IAM permissions and secure secrets management.

## Learning Objectives

This project aims to develop practical skills in:

- Java and Spring Boot backend development.
- REST API design and implementation.
- Relational database management.
- Docker and containerization.
- Automated testing and continuous integration.
- AWS networking, infrastructure, and deployment.
- Application security, monitoring, and scalability.
