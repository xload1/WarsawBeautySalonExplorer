# Warsaw Beauty Salon Explorer

Spring Boot application for browsing and editing Warsaw hair, nail and beauty salon data.

## Tech stack

- Java 17
- Spring Boot
- Spring Web MVC
- Thymeleaf
- Spring Data JPA
- Spring Data Specifications
- Spring Cache
- PostgreSQL
- Flyway
- Google Places API Text Search

## Database

The app expects PostgreSQL database settings from `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/salon_explorer
spring.datasource.username=salon_user
spring.datasource.password=salon_password
```

If the database and user are created manually, make sure the user can create objects in the `public` schema:

```sql
CREATE DATABASE salon_explorer;
CREATE USER salon_user WITH PASSWORD 'salon_password';
GRANT ALL PRIVILEGES ON DATABASE salon_explorer TO salon_user;

\c salon_explorer

GRANT USAGE, CREATE ON SCHEMA public TO salon_user;
ALTER SCHEMA public OWNER TO salon_user;
```

Flyway creates the application tables automatically on startup.

## Google Places import

Set the API key before running the application:

```powershell
$env:GOOGLE_MAPS_API_KEY="your_api_key_here"
```

On startup, if the local database contains fewer than `google.places.target-count` salons, the app queries Google Places Text Search for Warsaw beauty, hair, nail and barber salons across Warsaw districts.

Imported fields include name, address, district, phone, website, rating, review count, Google Maps URL, inferred services and price level when available.

## Run

```powershell
.\gradlew.bat bootRun
```

Open:

```text
http://localhost:8080/salons
```

REST API is also available:

```http
GET /api/salons
GET /api/salons/{id}
PATCH /api/salons/{id}
```

Salon list and detail reads are cached. Any manual salon update evicts the changed detail cache and clears cached list queries.

Supported list filters:

```http
GET /api/salons?district=Mokotow
GET /api/salons?service=manicure
GET /api/salons?search=hair
GET /api/salons?minRating=4.5
```

## What to improve next

- Add pagination and sorting to the list API and UI.
- Add admin authentication for editing salon data.
- Add audit log for manual changes.
- Add latitude/longitude and a map view.
- Add stronger deduplication using normalized name, address, phone and Google Place ID.
- Add optimistic locking error handling in the UI.
- Add Testcontainers-based integration tests.
