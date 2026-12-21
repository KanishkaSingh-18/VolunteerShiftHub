# Volunteer Shift Hub

A REST API built using Spring Boot for managing organizer profiles and volunteer shift listings. Organizers can create and manage their profiles, publish volunteer opportunities, and retrieve listings associated with their organization.

## Tech Stack

- Java 17
- Spring Boot 4.2.0
- Spring Web
- Spring Data JPA
- PostgreSQL
- Hibernate
- Maven
- Jakarta Bean Validation

## Project Structure

```text
src/main/java/edu/sst/volunteershifthub/
├── VolunteerShiftHubApplication.java
├── controller/
│   ├── OrganizerProfileController.java
│   └── VolunteerShiftController.java
├── dto/
│   ├── OrganizerProfileCreateRequest.java
│   ├── OrganizerProfileReplaceRequest.java
│   ├── OrganizerProfilePatchRequest.java
│   ├── OrganizerProfileResponse.java
│   ├── VolunteerShiftCreateRequest.java
│   ├── VolunteerShiftReplaceRequest.java
│   ├── VolunteerShiftPatchRequest.java
│   └── VolunteerShiftResponse.java
├── entity/
│   ├── OrganizerProfile.java
│   └── VolunteerShift.java
├── repository/
│   ├── OrganizerProfileRepository.java
│   └── VolunteerShiftRepository.java
└── service/
    ├── OrganizerProfileService.java
    └── VolunteerShiftService.java
```

## Features

### Organizer Profiles
- Create, retrieve, update, and list organizer profiles.
- Store organization name, unique contact email, mission, and cause tags.
- Search organizer profiles using tags.
- Prevent duplicate email addresses.

### Volunteer Shifts
- Create and manage volunteer shift listings.
- Store shift title, description, cause tags, and organizer reference.
- Retrieve listings belonging to a particular organizer.
- Search volunteer shifts using tags.
- Validate that the referenced organizer exists.

### Database Relationship

One organizer profile can have multiple volunteer shift listings.

The relationship is implemented using a `@ManyToOne` association in the `VolunteerShift` entity. Each listing references an existing organizer through `ownerId`.

Cause tags are stored using JPA `@ElementCollection`.

## Database Setup

The application uses PostgreSQL.

Create the database and user:

```sql
CREATE DATABASE volunteer_shift_hub;

CREATE USER volunteer_hub_user WITH PASSWORD 'your_password';

GRANT ALL PRIVILEGES ON DATABASE volunteer_shift_hub TO volunteer_hub_user;
```

Connect to the database:

```sql
\c volunteer_shift_hub
```

Grant schema permissions:

```sql
GRANT ALL ON SCHEMA public TO volunteer_hub_user;
```

### Local Configuration

Create the following file:

`src/main/resources/application-local.properties`

Add your own PostgreSQL credentials:

```properties
spring.datasource.username=volunteer_hub_user
spring.datasource.password=your_password
```

This file is intentionally excluded from Git using `.gitignore`. Do not commit database credentials.

The main `application.properties` activates the `local` profile and contains the database URL and JPA configuration.

## Running the Application

Make sure PostgreSQL is running.

From the project root, execute:

```bash
./mvnw spring-boot:run
```

The application starts at:

```text
http://localhost:8080
```

To run tests:

```bash
./mvnw test
```

## API Endpoints

Base URL: `http://localhost:8080`

### Organizer Profile APIs

Base path: `/api/profiles`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/profiles` | Create an organizer profile |
| GET | `/api/profiles` | Retrieve all profiles |
| GET | `/api/profiles/{id}` | Retrieve a profile by ID |
| PUT | `/api/profiles/{id}` | Replace an existing profile |
| PATCH | `/api/profiles/{id}` | Partially update a profile |
| GET | `/api/profiles/search?tag={tag}` | Search profiles by tag |

### Volunteer Shift APIs

Base path: `/api/listings`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/listings` | Create a volunteer shift |
| GET | `/api/listings` | Retrieve all listings |
| GET | `/api/listings/{id}` | Retrieve a listing by ID |
| PUT | `/api/listings/{id}` | Replace an existing listing |
| PATCH | `/api/listings/{id}` | Partially update a listing |
| GET | `/api/listings/search?tag={tag}` | Search listings by tag |
| GET | `/api/listings/by-owner/{ownerId}` | Retrieve listings by organizer ID |

## Sample API Requests

### 1. Create an Organizer Profile

**POST** `/api/profiles`

```json
{
  "organizationName": "River Cleanup Collective",
  "email": "river-team@example.test",
  "mission": "Organizes riverside cleanups",
  "tags": ["environment"]
}
```

### 2. Create a Volunteer Shift

**POST** `/api/listings`

```json
{
  "title": "Riverside sorting shift",
  "description": "Saturday 09:00 at the east entrance",
  "tags": ["cleanup"],
  "ownerId": 1
}
```

The `ownerId` must refer to an existing organizer profile.

### 3. Search by Tag

**GET** `/api/profiles/search?tag=ENVIRONMENT`

**GET** `/api/listings/search?tag=CLEANUP`

Tag searches are case-insensitive and match complete tags.

### 4. Retrieve Listings by Organizer

**GET** `/api/listings/by-owner/1`

Returns the volunteer shifts associated with organizer profile ID `1`.

## DTO Design

Separate DTOs are used for create, replace, patch, and response operations for both resources.

- **Create Request DTO:** Accepts the fields required to create a new record.
- **Replace Request DTO:** Accepts the complete editable state of an existing record.
- **Patch Request DTO:** Accepts fields for partial updates.
- **Response DTO:** Returns the resource details without exposing JPA entities directly.

Jakarta Bean Validation annotations are used for request validation, including required fields, email format, and positive owner IDs.

## PUT and PATCH Behaviour

### PUT
PUT replaces the complete editable state of a resource. All required fields must be supplied. The existing generated ID is preserved.

### PATCH
PATCH updates only the supplied non-null fields. Fields not supplied remain unchanged.

For the current implementation:
- A `null` value is treated as unchanged.
- Omitted fields and explicitly supplied `null` values cannot be distinguished using the current request DTOs.
- An empty tag set is rejected; at least one tag must remain.
- A supplied non-empty tag set replaces the existing tags.

The same update principles apply to organizer profiles and volunteer shift listings.

## HTTP Status Codes

| Status Code | Description |
|---|---|
| 200 OK | Successful retrieval or update |
| 201 Created | Resource successfully created |
| 400 Bad Request | Invalid request data |
| 404 Not Found | Requested resource or organizer does not exist |
| 409 Conflict | Duplicate organizer contact email |

List and search operations return an empty array when no matching records are found.

## Verification and Testing

The following operations were tested using Postman:

- Creating organizer profiles and volunteer shift listings.
- Retrieving individual records and all records.
- Updating records using PUT.
- Partially updating records using PATCH.
- Searching by tags using mixed-case queries.
- Retrieving listings by organizer ID.
- Handling duplicate email addresses.
- Handling invalid request data.
- Handling missing profiles, listings, and organizers.
- Returning empty arrays for searches with no matching records.
- Verifying that data persists after restarting the application.

The tested API operations returned the expected HTTP status codes.

## Postman Collection

An importable Postman collection is included in:

```text
postman/VolunteerShiftHub.postman_collection.json
```

Import this file into Postman to access the API requests.

## Scope

This implementation focuses on organizer profile management and volunteer shift listing management.

Features such as event publishing, capacity enforcement, volunteer signups, and cancellations are outside the scope of this assignment.