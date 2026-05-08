# Hospital Management System

Spring Boot application for managing patient visits in a hospital.

## Requirements

- Java 17+
- MySQL Server

## Setup

1. Make sure MySQL is running on `localhost:3306` with user `root` / password `root` (configurable in `application.properties`)
2. The database is created automatically on first run
3. Run: `./mvnw spring-boot:run`
4. Open http://localhost:8080

## Default Users

All users have password: `Testing1!`

| Username  | Role      |
|-----------|-----------|
| admin     | Admin     |
| doctor    | Doctor    |
| doctor2   | Doctor    |
| secretary | Secretary |
| patient   | Patient   |

## REST API

```
POST /api/authenticate  (body: {"username":"admin","password":"Testing1!"})
GET  /allpatientsjson    (header: Authorization: Bearer <token>)
```
