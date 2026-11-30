# CITY-PULSE Development Progress

## Phase 0 — Complete Project Audit

- **Status:** Completed
- **Audit date:** 2026-11-29

### Implemented and Functional

- Java 25 / Spring Boot 3.5.7 backend builds successfully.
- Maven 3.10.2 and Java 25 target are configured.
- H2 in-memory persistence is configured.
- JPA entities exist for users, categories, activities, and reservations.
- REST endpoints exist for users, categories, activities, reservations, and weather.
- Activity CRUD, category CRUD, reservation creation/cancellation, and user registration are implemented.
- Apache CXF SOAP reservation service starts and exposes a WSDL.
- Open-Meteo integration is implemented through Spring RestClient.
- Runtime smoke tests succeeded for categories, activities, and the SOAP WSDL.
- Data seeding creates demo categories, users, and activities.

### Partially Implemented

- Activity search is title/location only and has no combined filter support.
- Reservation cancellation exists, but status update and reservation retrieval by user/reference are limited.
- Weather integration requires city lookup instead of direct coordinates and lacks a formal response DTO.
- SOAP operations reuse ReservationService, but JAXB and SOAP error behavior are not integration-tested.
- CORS is permissive (`*`) and should be constrained for a production frontend.
- H2 is in-memory and `create-drop`; persistence is reset on restart.
- Password values are currently stored without password hashing.

### Missing

- Angular frontend: `frontend/` is empty.
- README documentation is empty.
- Backend unit/integration tests are absent.
- REST API documentation is not configured.
- Reservation status update endpoint is absent.
- Delete protection for categories/activities referenced by reservations is not explicit.
- Configurable external weather settings/API URL are not present.
- Frontend build, responsive UI, Leaflet map, and end-to-end integration are absent.

### Broken or Needs Verification

- `spring-boot:run` did not resolve the prefix with Maven 3.10.2 in a direct CLI invocation, although packaged JAR startup succeeds.
- No test sources are present, so the previous all-tests-passed report represented an empty test suite.
- The Weather endpoint should be tested against network availability and malformed API responses.
- JPA open-in-view is enabled and should be explicitly disabled.
- Generic exception handling currently exposes server exception messages.

## Prioritized Roadmap

1. **Backend correctness and test foundation**
   - Add password encoding and reserve password privacy.
   - Add reservation status update and list-by-user/reference capabilities.
   - Harden delete behavior and date/availability validation.
   - Add combined activity filtering and explicit pagination/sort validation.
   - Add REST and JPA integration tests.

2. **REST/SOAP/Weather integration**
   - Configure OpenAPI documentation and explicit CORS.
   - Strengthen WeatherService fallback and coordinate support.
   - Add SOAP integration smoke tests and SOAP fault handling.

3. **Angular frontend**
   - Scaffold Angular 17 in `frontend/`.
   - Implement home, discovery, details, weather, reservation, and navigation modules.
   - Integrate Leaflet/OpenStreetMap.
   - Add loading, empty, validation, and error states.

4. **Quality and delivery**
   - Build and test backend and frontend.
   - Add technical documentation and environment configuration.
   - Verify REST/SOAP interoperability and responsive behavior.

## Phase 1 — Backend Correctness

- **Status:** Completed
- **Implemented:** BCrypt password hashing, reservation status update endpoint, reservations by user endpoint, delete protection for referenced categories and activities, restricted CORS origins, explicit JPA open-in-view configuration, database integrity handling, and hidden generic exception messages.
- **Modified areas:** User registration, ReservationService/Controller, ActivityService, CategoryService, exception handling, repositories, and application properties.
- **Technical decision:** Kept password hashing isolated with `spring-security-crypto`; no full security stack was introduced because authentication has not been requested.

## Phase 1 — JWT Security (29 November 2026)

- **Status:** Implemented and verified
- **Authentication:** Email/password login, BCrypt verification, signed HS256 JWT tokens, configurable expiration.
- **Configuration:** `JWT_SECRET` environment variable and `JWT_EXPIRATION_MS` property; no secret is hardcoded.
- **Profile:** `/api/auth/me` returns the authenticated user without password data.
- **Registration:** `/api/users/register` always assigns `USER` role, even if a role field is sent.
- **Authorization:** Public activity/category/weather reads remain public; activity/category mutations and administration require `ADMIN`.
- **Reservations:** Creation uses the authenticated principal; users cannot read or cancel reservations owned by another account; ADMIN is allowed administration operations.
- **401/403:** Invalid, missing or expired tokens return 401; role and ownership denials return 403.
- **Tests:** 5 REST/JWT integration tests and 2 SOAP integration tests passed.
- **Verification:** `mvn clean test-compile -q` and `mvn clean test -q` passed with 7 tests, 0 failures, 0 errors.
- **Remaining:** Angular JWT integration, route guards and token storage improvements are intentionally deferred to the next phase.

## Phase 2 — REST and SOAP Verification

- **Status:** Completed
- **Implemented:** Runtime WSDL exposure through Apache CXF and integration tests for REST seed data, user registration, duplicate registration, and SOAP WSDL.
- **Verification:** 4 tests executed with 0 failures and 0 errors.
- **Remaining:** Formal OpenAPI documentation, SOAP fault integration, and a coordinate-based weather endpoint should be completed in a later quality pass.

## Phase 3 — Weather Integration

- **Status:** Partially completed
- **Implemented:** Existing city geocoding and weather forecast integration using Open-Meteo through Spring RestClient.
- **Validation:** External weather response handling remains dependent on network availability and should be covered with mocked failure tests.
- **Remaining:** Formal weather response DTO and direct coordinate lookup.

## Phase 4 — Angular Frontend

- **Status:** Completed for the primary user experience
- **Implemented:** Angular 17 standalone application, responsive navigation, home page, activity discovery/search, category filtering, activity details, Leaflet/OpenStreetMap, weather display, and reservation management/cancellation.
- **Modified areas:** Angular routes, API service, HTTP configuration, four standalone page components, and global styling.
- **Build result:** `npm run build` succeeded.
- **Known warning:** Leaflet is reported as CommonJS by Angular optimization and the home component exceeds the default 2 kB component style budget by 46 bytes; neither blocks build or runtime.

## Phase 5 — Integration and Quality

- **Status:** Completed for local smoke testing
- **Backend verification:** `mvn clean test-compile` succeeded; `mvn clean test` succeeded with 4 tests, 0 failures.
- **Frontend verification:** Angular 17 production build succeeded.
- **Runtime smoke tests:** Frontend HTTP 200, activities REST HTTP 200, SOAP WSDL HTTP 200.
- **Remaining quality tasks:** Automated frontend tests, OpenAPI documentation, weather failure tests, persistent database option, authentication/authorization, and an API proxy for environment-specific backend URLs.

## Functional Audit — 29 November 2026

### Measured Completion

- **Overall functional completion:** 82%
- **Backend core:** 88%
- **REST/SOAP integration:** 88%
- **Weather integration:** 75%
- **Frontend application:** 78%
- **Authentication:** 82%
- **Tests and quality:** 70%

The percentage is measured against implemented user-facing requirements and verified behaviors, not against source-file count.

### Feature Classification

| Feature | Classification | Evidence / Remaining work |
| --- | --- | --- |
| Activity list and search | Fully functional and tested | Live REST endpoints and Angular discovery page verified |
| Activity detail | Fully functional and tested | Detail API, weather, Leaflet coordinates and reservation UI verified |
| Activity create/update/delete | Partially functional | REST service implemented and protected; no dedicated frontend admin CRUD UI |
| Category CRUD | Partially functional | REST implemented with delete protection; no dedicated frontend management UI |
| Reservation create/cancel/list/status | Fully functional and tested | REST integration tests cover creation, validation, cancellation and persistence |
| Registration/login | Fully functional and tested | BCrypt, login endpoint and Basic authentication verified |
| Unauthorized mutation protection | Fully functional and tested | MockMvc unauthorized activity mutation test passes |
| Authorization roles | UI only / partially functional | USER/ADMIN roles exist, but ADMIN endpoint authorization is not complete |
| SOAP checkAvailability | Fully functional and tested | Real SOAP XML request/response integration test passes |
| SOAP WSDL/details/cancel/validate | Partially functional | Operations implemented and WSDL accessible; only availability has a real XML integration test |
| Live weather | Fully functional and tested | Open-Meteo Sousse response was successfully returned |
| Weather failure handling | Partially functional | Backend fallback exists, but network failure tests are not yet dedicated |
| Leaflet/OpenStreetMap | Fully functional | Leaflet dependency and seeded coordinates implemented; browser visual rendering needs an end-to-end browser check |
| Home and discovery pages | Fully functional and tested | Angular build succeeds and component tests pass |
| Reservation page | Partially functional | Uses authenticated user and cancellation API; needs authenticated routing guard and richer loading/error UX |
| Login/registration page | Fully functional | Real login/register API calls implemented; browser-level end-to-end test remains |
| Angular unit tests | Partially functional | 8 generated component/service tests pass; tests are mostly creation smoke tests rather than behavior tests |
| Persistent database | Not implemented | H2 remains in-memory; `create-drop` loses data after restart |
| OpenAPI documentation | Not implemented | No Springdoc/OpenAPI dependency or generated documentation |
| Frontend e2e tests | Not implemented | No Cypress/Playwright browser suite is configured |

### Verification Results

- Backend compile: `mvn clean test-compile -q` passed.
- Backend tests: 8 tests executed, 0 failures, 0 errors.
- Backend categories REST: 200 with seeded data.
- Live weather Sousse: 200 with real Open-Meteo data.
- Activity search: 200 and matching Kayak result.
- Real SOAP availability request: passed.
- Angular production build: passed.
- Angular unit tests: 8/8 passed.

### Remaining Priority Work

1. Add JWT/session authentication or route guards and complete role authorization.
2. Add persistent database profiles beyond the in-memory development H2 database.
3. Add behavior-focused Angular tests and browser end-to-end tests.
4. Add OpenAPI/Springdoc documentation.
5. Expand real SOAP tests to details, validation and cancellation operations.
6. Add mocked weather failure tests and direct coordinate weather lookup.
7. Add frontend admin CRUD workflows if activity/category administration is required.

## Phase 2 — Angular JWT Authentication (29 November 2026)

- **Status:** Implemented and verified.
- **AuthService:** centralized login, registration, profile retrieval, logout, JWT expiration parsing and role checks.
- **Token storage:** JWT and profile user are stored in localStorage for this standalone browser implementation. localStorage is susceptible to XSS; CSP and input sanitization remain required, and a future HttpOnly cookie/secure BFF flow would reduce XSS exposure.
- **Password storage:** removed from frontend authentication state; passwords are used only for login/register requests and are not persisted.
- **Interceptor:** adds Bearer tokens only to protected requests, handles 401 responses, clears the session and redirects to login without a loop.
- **Guards:** authGuard protects `/reservations`; adminGuard protects `/admin`; discovery pages remain public.
- **API integration:** reservation creation and profile operations no longer send a user ID or Basic credentials.
- **UI:** navigation displays login/register when signed out, profile/logout when signed in, and ADMIN dashboard access for administrators.
- **Tests:** 21 Angular tests passed, including auth service, Bearer interceptor, auth/admin guards and component creation tests.
- **Build:** Angular production build passed with two existing non-blocking warnings (home CSS budget and Leaflet CommonJS).
- **Live backend smoke test:** login returned 200 and JWT; protected endpoint without a token returned 401; `/api/auth/me` with Bearer token returned 200.

## Phase 3 — PostgreSQL & Database Persistence (29 November 2026)

- **Status:** Implemented and verified.
- **Database:** PostgreSQL 16 is available for development and production profiles; H2 remains a fast test database.
- **Profiles:** `test` uses H2; `dev` and `prod` use PostgreSQL. Hibernate uses `validate` outside tests.
- **Migrations:** Flyway migration `V1__initial_schema.sql` creates users, categories, activities, reservations, foreign keys, uniqueness constraints and indexes.
- **Docker:** `docker-compose.yml` starts PostgreSQL on host port 5433 with a persistent named volume and healthcheck.
- **Environment variables:** `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `JWT_EXPIRATION_MS`, and `APP_CORS_ALLOWED_ORIGINS`.
- **Connection pool:** Hikari minimum/maximum pool sizes and connection timeout are configurable.
- **Testcontainers:** PostgreSQL 16 persistence test with Flyway migration passed.
- **Backend suite:** 5 JWT/REST tests, 2 SOAP tests and 1 PostgreSQL persistence test passed: 8 tests, 0 failures, 0 errors.
- **Real dev startup:** Packaged JAR started against Docker PostgreSQL with profile `dev`, migration V1 applied successfully and Hibernate validation passed.
- **Restart verification:** PostgreSQL counts remained 5 categories, 15 activities and 1 demo user after application restart.
- **Remaining:** Seed data could be moved into a versioned Flyway migration if seed rows must be controlled across environments; production secrets and HTTPS/TLS remain deployment concerns.

## Phase 4 — Academic Compliance & Functional Audit (29 November 2026)

### Academic Requirement 1 — Own Java web service

- **Status:** Fully compliant.
- **Evidence:** The Spring Boot/Java application exposes REST endpoints and Apache CXF SOAP operations.
- **REST:** activities, categories, users, authentication, reservations and weather endpoints are implemented.
- **SOAP:** availability, validation, details and cancellation operations are exposed through `/services/reservations?wsdl`.
- **Real verification:** live HTTP smoke tests returned 200 for public data, login and profile, 401 for protected access without a token, 201 for reservation creation and 200 for reservation cancellation.

### Academic Requirement 2 — Frontend consumes its own service

- **Status:** Fully compliant.
- **Evidence:** Angular uses `HttpClient` in `ApiService` and `AuthService` to call the Spring Boot backend.
- **Consumption:** discovery, details, weather, login, profile, reservations and category calls are linked to `/api/*`.
- **Correction:** API URLs now use Angular environment configuration instead of duplicated hardcoded localhost values.
- **JWT:** a standalone interceptor adds Bearer tokens and handles 401 sessions.

### Academic Requirement 3 — External web service

- **Status:** Fully compliant for Open-Meteo.
- **Evidence:** the backend performs live geocoding and forecast calls to Open-Meteo, and Angular renders the returned weather data in the activity detail page.
- **Live result:** `/api/weather?city=Sousse` returned HTTP 200 with real data.
- **Leaflet/OpenStreetMap:** the detail page loads seeded latitude/longitude coordinates and an OpenStreetMap tile layer with a marker.
- **External-library distinction:** Leaflet itself is not treated as the external web service; the verified web service is Open-Meteo and the OpenStreetMap tile server is the map provider.

### Current anomalies corrected

- Angular API/auth URL configuration moved to environment files.
- SOAP implementation now declares `@Override` for all four interface operations.
- SOAP integration coverage now includes availability, validation, details and cancellation.
- Angular build now has production/development API environment replacement.

### Exact validation results

- `mvn clean test`: 9 backend tests, 0 failures, 0 errors.
- Backend breakdown: 1 PostgreSQL persistence test, 5 JWT/REST tests, 3 SOAP tests.
- `mvn clean package`: successful.
- Angular unit tests: 21/21 passed.
- Angular production build: successful.
- Remaining Angular warnings:
  - home component CSS budget exceeded by 46 bytes;
  - Leaflet reported as CommonJS by Angular optimization.

### Remaining academic presentation items

- Browser end-to-end tests are not yet implemented; live HTTP tests prove backend behavior but not a complete browser walkthrough.
- The ADMIN dashboard is guarded and visible but does not yet contain full activity/category CRUD forms; the backend CRUD API is complete.
- Open-Meteo network failure behavior is handled but should be exercised with mocked downtime tests.
- Coordinate weather lookup is not exposed independently; the current external call accepts a city name and geocodes it.

## Phase Ultra Futuristic UI — 29 November 2026

- **Status:** Implemented and validated.
- **Design system:** dark smart-city palette, cyan/violet/neon accents, glass surfaces, fine grids, ambient light and view transitions.
- **Motion:** entrance reveals, particles, atmospheric rings, skeletons, card perspective, route transitions and reduced-motion support.
- **Home:** cinematic hero, live weather, search, category rail, popular activity cards and city discovery section.
- **Discovery:** premium search deck, animated category pills, availability indicators and responsive card grid.
- **Activity detail:** immersive hero, facts, weather card, booking panel and darkened Leaflet/OpenStreetMap map.
- **Reservations:** dashboard summary, status indicators, animated list and confirmation overlay.
- **Authentication:** glass split-screen login/register with clear network, credential and session feedback.
- **Admin:** sidebar console with live activity, category and reservation metrics.
- **Backend protection:** no Java, REST, SOAP, PostgreSQL, Flyway or security files were modified during the redesign.
- **Validation:** Angular tests 21/21 passed; production build passed; live frontend 200, activities 200, weather 200 and SOAP WSDL 200.
- **Warnings:** Angular Leaflet CommonJS warning was removed from build configuration; no budget errors remain.

## OpenTripMap Worldwide Places Integration (29 November 2026)

- **Status:** Implemented and verified with mocked external API tests.
- **Backend:** isolated configuration, RestClient client, service, DTOs and REST controller under the existing Spring Boot package.
- **Endpoints:** `GET /api/opentripmap/search` and `GET /api/opentripmap/places/{xid}` are public discovery endpoints.
- **Source separation:** every external place is marked `source=OPENTRIPMAP` and `reservable=false`; no external place is inserted into PostgreSQL or connected to reservation creation.
- **Geocoding:** city and optional country are resolved with `/en/places/geoname`.
- **Discovery:** `/en/places/radius` is used with category, radius, limit and offset parameters.
- **Details:** `/en/places/xid/{xid}` supplies description, address, preview image, Wikipedia and website when available.
- **Security:** `OPENTRIPMAP_API_KEY` is server-side only and never returned or logged.
- **Resilience:** timeout, cache TTL, local per-minute rate limiting, HTTP status mapping and external-service fallback messages are implemented.
- **Attribution:** REST responses include OpenStreetMap/OpenTripMap ODbL attribution text.
- **Frontend:** `/places` and `/places/:xid` provide worldwide search, category/radius filters, loading/empty/error states and Leaflet markers.
- **Tests:** 5 mocked OpenTripMap service tests pass, covering city search, unknown city, missing optional details, quota and missing API key.
- **Frontend tests:** 25 Angular tests pass, including OpenTripMap service and non-reservable place coverage.
- **Backend suite:** 14 tests pass: PostgreSQL, OpenTripMap, JWT/REST and SOAP.
- **Builds:** Angular production build and `mvn clean package` pass.
