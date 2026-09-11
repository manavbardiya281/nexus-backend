# NEXUS Backend

This repository contains the backend foundation for the NEXUS AI hackathon MVP.

What's included:
- Common response/exception layer
- JWT security pieces (JwtService, filter, UserDetailsService)
- Configs (Security, CORS, Redis, AI placeholder)
- Core entities: User (Role enum), Technology, Skill, UserSkill
- Repositories, basic services, and controllers for Technology and Skill

Prerequisites
- Java 17+
- Maven 3.6+
- MySQL (or change datasource to H2 for quick local runs)
- Redis (optional, required for caching/rate limiting)
- Lombok plugin enabled in your IDE

Quickstart (local)
1. Configure application properties: src/main/resources/application.properties (see file or set env vars)
2. Create a MySQL database: `CREATE DATABASE nexus;`
3. Build and run:
   mvn clean package
   mvn spring-boot:run

Or with Docker (example):
- Run MySQL and Redis using docker-compose (not provided in this repo yet)

Next recommended steps
1. Implement Auth endpoints (register/login) to issue JWT tokens.
2. Add DTOs and validation for controllers.
3. Add CI (GitHub Actions) with build and basic tests.

If you want, I can implement the Auth flow next and push it to a branch or main—tell me which.
