# NEXUS Backend

NEXUS Backend is a Java and Spring Boot REST API for an AI-assisted learning platform. It provides account authentication with JWTs, technology and skill catalogs, assessment workflows, and learning-path generation. The codebase is organized around controllers, services, repositories, and domain entities.

## What this repository does

- Registers users and authenticates them with JWT bearer tokens.
- Provides technology and skill catalog endpoints.
- Contains assessment and AI-assisted assessment components.
- Contains learning-path generation components.
- Provides shared API response and exception handling.
- Uses MySQL for persistence and Redis for local supporting services.

Some AI integrations are placeholders or mocks and need provider configuration before connecting to an external AI service.

## Requirements

- Java 17
- Maven 3.6+
- Docker Compose v2

## Start locally

Start MySQL and Redis:

```bash
docker compose up -d
```

Set application environment variables. These examples match the local Docker Compose defaults; use unique credentials outside local development.

```bash
export SPRING_DATASOURCE_URL='jdbc:mysql://localhost:3306/nexus?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC'
export SPRING_DATASOURCE_USERNAME='nexus'
export SPRING_DATASOURCE_PASSWORD='nexus_dev_password'
export SPRING_DATA_REDIS_HOST='localhost'
export SPRING_DATA_REDIS_PORT='6379'
export JWT_SECRET='replace-with-a-random-value-of-at-least-32-characters'
```

Optional environment variables:

| Variable | Default | Purpose |
| --- | --- | --- |
| `SERVER_PORT` | `8080` | HTTP port |
| `SPRING_JPA_HIBERNATE_DDL_AUTO` | `update` | Hibernate schema mode; use a migration strategy for production |
| `SPRING_JPA_SHOW_SQL` | `false` | Enable SQL logging |
| `JWT_EXPIRATION_MS` | `86400000` | Token lifetime in milliseconds |
| `AI_PROVIDER_URL` | empty | Optional AI provider URL |
| `AI_PROVIDER_KEY` | empty | Optional AI provider credential |

Build and run tests, then start the application:

```bash
mvn clean test
mvn spring-boot:run
```

The API listens on `http://localhost:8080`.

## Authentication

Auth routes use the `/api/v1/auth` prefix.

### Register

`POST /api/v1/auth/register`

```json
{
  "name": "Ada Lovelace",
  "email": "ada@example.com",
  "password": "a-strong-password"
}
```

### Login

`POST /api/v1/auth/login`

```json
{
  "email": "ada@example.com",
  "password": "a-strong-password"
}
```

Both endpoints return the common API response containing a bearer token. Use it for protected endpoints:

```text
Authorization: Bearer <token>
```

`GET /api/v1/auth/me` returns the authenticated user profile.

## Local services

`docker compose up -d` starts MySQL on port `3306` and Redis on port `6379`. Compose credentials are for local development only. Do not reuse them in production.

## Tests and CI

Run the test suite with:

```bash
mvn test
```

GitHub Actions runs Maven tests on pushes and pull requests.

## Security notes

- Do not commit credentials, private keys, or production JWT signing keys.
- Set database credentials and `JWT_SECRET` through environment variables or a secret manager.
- Rotate any real credentials that were previously committed. Removing a value from the current file does not remove it from Git history.
- Review endpoint authorization, database migration strategy, and AI provider configuration before production deployment.

## Contributing

Make focused changes, add or update tests for behavior changes, and run `mvn test` before opening a pull request.
