# CITY-PULSE

CITY-PULSE is a full-stack urban activity discovery and reservation platform.

## Stack

- Java 25 and Spring Boot 3.5.7
- Maven 3.10.2
- Spring Data JPA and H2
- REST APIs and Apache CXF SOAP/JAXB
- Angular 17 and Leaflet/OpenStreetMap
- Open-Meteo weather API

## Run Locally

### Backend

```bash
cd backend/city-pulse-api
export JAVA_HOME=/home/eya/.jdk/jdk-25
export PATH="$JAVA_HOME/bin:/home/eya/.maven/maven-3.10.2/bin:$PATH"
mvn clean test
mvn clean package
java -jar target/city-pulse-api-0.0.1-SNAPSHOT.jar
```

Backend URL: `http://localhost:8080`  
H2 console: `http://localhost:8080/h2-console`  
SOAP WSDL: `http://localhost:8080/services/reservations?wsdl`

### Frontend

```bash
cd frontend
npm install
npm start
```

Frontend URL: `http://localhost:4200`

## Main REST Resources

- `GET /api/activities`
- `GET /api/activities/search?q=...`
- `GET /api/activities/{id}`
- `POST /api/activities`
- `PUT /api/activities/{id}`
- `DELETE /api/activities/{id}`
- `GET /api/categories`
- `GET /api/weather?city=Sousse`
- `POST /api/reservations`
- `GET /api/reservations/user/{userId}`
- `PUT /api/reservations/{id}/status`
- `PUT /api/reservations/{id}/cancel`
- `POST /api/users/register`

## Development Documentation

See `docs/DEVELOPMENT_PROGRESS.md` for the audit, implementation status, technical decisions, and verification results.

## PostgreSQL Development

Start PostgreSQL:

```bash
cp .env.example .env
docker compose up -d postgres
```

Start the backend on the `dev` profile:

```bash
cd backend/city-pulse-api
export SPRING_PROFILES_ACTIVE=dev
export DB_URL=jdbc:postgresql://localhost:5433/citypulse
export DB_USERNAME=citypulse
export DB_PASSWORD=replace-with-a-strong-password
export JWT_SECRET=replace-with-at-least-32-random-characters
java -jar target/city-pulse-api-0.0.1-SNAPSHOT.jar
```

Production requires `SPRING_PROFILES_ACTIVE=prod` and environment variables `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, and `JWT_SECRET`. Flyway migration files are in `src/main/resources/db/migration`.
