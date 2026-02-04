# MyEcommerce API

Simple Spring Boot REST API scaffold with:

- Java 17
- Maven
- Spring Web
- Spring Data JPA
- Spring Security (basic)
- MySQL
- Lombok

Quick start:

1. Configure MySQL and update `src/main/resources/application.properties` with credentials.
2. Build and run:

```bash
mvn clean package
mvn spring-boot:run
```

Register a user (example):

```bash
curl -X POST http://localhost:8080/api/auth/register -H "Content-Type: application/json" -d '{"username":"alice","password":"pass"}'
```
