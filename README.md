# AWS Three-Tier Student Management Application

A Java Spring Boot REST API application developed as a practical learning project for building and deploying a three-tier application on AWS.

## Technology Stack

- Java 25
- Spring Boot 4.2.1
- Maven
- Spring Data JPA
- MySQL 8.4
- Docker and Docker Compose
- H2 Database for automated tests
- Apache Commons CSV
- JUnit 5 and Mockito

## Features

- Student CRUD REST APIs
- Input validation
- Duplicate email protection
- CSV bulk student import
- CSV import error reporting
- Pagination and sorting
- Database persistence
- Automated unit and integration tests

## Project Structure

```text
aws-three-tier/
├── src/
│   ├── main/
│   │   ├── java/com/learning/awsthreetier/
│   │   └── resources/
│   └── test/
│       ├── java/
│       └── resources/
├── .env.example
├── docker-compose.yml
├── pom.xml
├── mvnw
└── README.md
```

## Local Setup

### 1. Prerequisites

- Java 25
- Docker Desktop
- Git

### 2. Configure environment variables

Copy the example environment file:

```bash
cp .env.example .env
```

Update `.env` with your own database credentials.

### 3. Start MySQL

```bash
docker compose up -d
```

### 4. Run the application

```bash
set -a
source .env
set +a
./mvnw spring-boot:run
```

Application runs at:

`http://localhost:8080`

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/students` | Create student |
| GET | `/api/students` | List students |
| GET | `/api/students/{id}` | Get student |
| PUT | `/api/students/{id}` | Update student |
| DELETE | `/api/students/{id}` | Delete student |
| POST | `/api/students/import` | Import students using CSV |
| GET | `/api/students/import/errors/{reportId}` | Download import error report |

## Automated Tests

Run the complete test suite:

```bash
./mvnw clean test -Dspring.profiles.active=test
```

Current test status: 35 tests passed.

## Project Roadmap

- [x] Local Spring Boot application
- [x] MySQL integration using Docker
- [x] REST API development
- [x] CSV bulk import
- [x] Unit and integration testing
- [x] Pagination and sorting
- [ ] GitHub repository and CI/CD
- [ ] AWS VPC and RDS deployment
- [ ] Application deployment on AWS
- [ ] Load balancing and monitoring

## Security

Database credentials are stored in `.env` and excluded from version control. Use `.env.example` as a configuration template.

## Learning Objective

Build practical experience with Java backend development, databases, Docker, AWS infrastructure, and CI/CD through incremental implementation of a three-tier application.