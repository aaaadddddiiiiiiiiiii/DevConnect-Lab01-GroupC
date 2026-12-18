# DevConnect API · Lab 01 · Group C

Spring Boot REST API with two modules, **Developer** and **Project**. Every endpoint goes from HTTP request → controller → service → JPA repository → PostgreSQL and back, with DTOs at the API boundary (no entities are accepted or returned by controllers).

Starter: `github.com/ayushsharmasst/DevConnectGroupC`. Group C packages, entities and layering were kept.

## Setup

**Requirements:** Java 17+, PostgreSQL. Maven comes with the `./mvnw` wrapper.

1. Create the database and user (in `psql` as a superuser):
   ```sql
   CREATE USER devconnect_c WITH PASSWORD 'choose-a-password';
   CREATE DATABASE devconnectc OWNER devconnect_c;
   ```
2. Set the password as an environment variable. No password is committed to this repo.
   ```bash
   # macOS / Linux
   export DB_PASSWORD=choose-a-password
   # Windows PowerShell
   $env:DB_PASSWORD="choose-a-password"
   ```
   Optional overrides: `DB_URL` (default `jdbc:postgresql://localhost:5432/devconnectc`) and `DB_USERNAME` (default `devconnect_c`).
3. Run the app: `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`).
4. Check that it's running: `GET http://localhost:8080/health`.

Tables are created by Hibernate (`ddl-auto=update`), so data survives restarts.

## Endpoints

Base URL: `http://localhost:8080/api/v1`

### Developers: `/developers`

| Method | Path | Body | Success | Errors |
|---|---|---|---|---|
| POST | `/developers` | `CreateDeveloperRequest` | 201 + `DeveloperResponseDTO` | 400 invalid, 409 email/phone taken |
| GET | `/developers?page=0&size=20&sort=name&order=asc` | none | 200 + page of `DeveloperResponseDTO` | none |
| GET | `/developers/{id}` | none | 200 + `DeveloperResponseDTO` | 404 |
| PUT | `/developers/{id}` | `UpdateDeveloperRequestDTO` | 200 + `DeveloperResponseDTO` | 400, 404, 409 |
| PATCH | `/developers/{id}` | `PatchDeveloperRequestDTO` | 200 + `DeveloperResponseDTO` | 400, 404, 409 |
| GET | `/developers/search?skill=Java` | none | 200 + list (`[]` if no match) | 400 blank/missing skill |

### Projects: `/projects`

| Method | Path | Body | Success | Errors |
|---|---|---|---|---|
| POST | `/projects` | `CreateProjectRequestDTO` | 201 + `ProjectResponseDTO` | 400, 404 unknown owner, 409 duplicate title for owner |
| GET | `/projects` | none | 200 + list (`[]` if none) | none |
| GET | `/projects/{projectId}` | none | 200 + `ProjectResponseDTO` | 404 |
| PUT | `/projects/{projectId}` | `UpdateProjectRequestDTO` | 200 + `ProjectResponseDTO` | 400, 404, 409 |
| PATCH | `/projects/{projectId}` | `PatchProjectRequestDTO` | 200 + `ProjectResponseDTO` | 400, 404, 409 |
| GET | `/projects/search?skill=Java` | none | 200 + list (`[]` if no match) | 400 |
| GET | `/projects/developer/{developerId}` | none | 200 + list (`[]` if none) | 404 unknown developer |

Errors use the `ErrorResponseDTO` shape: `status`, `error`, `message`, `path`, `timestamp`, plus `errors` (field → message) on validation failures.

## Request / response fields

### Developer requests

| Field | Type | Create (POST) | Full update (PUT) | Partial update (PATCH) |
|---|---|---|---|---|
| `name` | string, 2–100 chars | required | required | optional |
| `email` | valid email, unique | required | required | optional |
| `phoneNumber` | `+<code>-<number>`, e.g. `+91-9876543210`, unique | required | required | optional |
| `bio` | string, max 1000 chars | required | required | optional |
| `yearsOfExperience` | number 0–60 | required | required | optional |
| `city` | string | optional | optional, cleared if omitted | optional, `""` clears |
| `githubUrl` | string | optional | optional, cleared if omitted | optional, `""` clears |
| `linkedInUrl` | string | optional | optional, cleared if omitted | optional, `""` clears |
| `skills` | list of skill names | optional | optional, cleared if omitted | optional, `[]` clears |

**`DeveloperResponseDTO`:** `developerId`, `developerName`, `developerEmail`, `developerPhoneNumber`, `bio`, `city`, `skills` (sorted names), `githubUrl`, `linkedInUrl`, `yearsOfExperience`, `createdAt`, `updatedAt`.

The list endpoint returns a page wrapper: `content`, `page`, `size`, `totalElements`, `totalPages`, `first`, `last`, `empty`.

### Project requests

| Field | Type | Create (POST) | Full update (PUT) | Partial update (PATCH) |
|---|---|---|---|---|
| `projectTitle` | string, unique per owner | required | required | optional |
| `projectDescription` | string | required | required | optional |
| `ownerId` | developer ID | required | not allowed (owner is fixed) | not allowed |
| `githubUrl` | string | optional | optional, cleared if omitted | optional, `""` clears |
| `skills` | list of skill names (tech stack) | optional | optional, cleared if omitted | optional, `[]` clears |

**`ProjectResponseDTO`:** `projectId`, `projectTitle`, `projectDescription`, `githubUrl`, `skills`, `owner` (`{developerId, developerName}`), `memberCount`, `createdAt`.

### Design decisions

- **Server-controlled fields:** IDs, `createdAt` and `updatedAt` are never read from requests. PUT/PATCH keep the existing ID and creation time.
- **PUT vs PATCH:** PUT replaces the whole editable resource, so omitted optional fields are cleared. PATCH only changes fields that are present.
- **Explicit `null` in PATCH** is treated the same as an omitted field (no change). To clear an optional text field, send an empty string `""`. To clear skills, send `[]`. Required fields can be changed by PATCH but not cleared.
- **Separate DTOs:** create and update are separate classes because their contracts differ: PUT clears omitted fields, and project PUT has no `ownerId`.
- **Relationships in responses:** a project's owner is a bounded summary (`id` + `name`) and members are only counted, so JSON never nests entity graphs or recurses.
- **Skills:** sent as names. Existing skills are matched case-insensitively and unknown names are created. Skill searches are case-insensitive and use the `Developer.skills` and `Project.techStack` relationships through JPQL with `DISTINCT`.
- **Projects by developer:** returns projects the developer owns or is a member of. On create, the owner is also saved as a `ProjectMember` with role `ADMIN` (the Group C enum has no `OWNER`).
- **Duplicate rules:** developer email and phone number must be unique. One owner can't have two projects with the same title (case-insensitive). Both return 409.
- **Empty results:** list and search endpoints return `200 []`. An unknown ID returns 404.

### Changes to the starter

- `Project.memberIds` used the collection table name `project_members`, which is the same table as the `ProjectMember` entity. Renamed it to `project_member_ids` so the schema can be generated.
- `Developer.setSkills` / `addSkills` didn't store the list they were given. Fixed.
- `Developer.updatedAt` is now also set on create.
- The DB password was removed from `application.properties` and is read from `DB_PASSWORD`.
- Added 404 / 409 / 400 handlers to the existing `GlobalExceptionHandler`, plus a new `DuplicateResourceException`.
- Replaced the in-memory store and placeholder returns with JPA repositories (`DeveloperRepository`, `ProjectRepository`, `SkillRepository`).

## Verification checklist

Postman collection: [`postman/DevConnect-Lab01-GroupC.postman_collection.json`](postman/DevConnect-Lab01-GroupC.postman_collection.json). Import it and run the requests in order. The `developerId` and `projectId` variables are saved automatically.

| # | Check | Expected | Done |
|---|---|---|---|
| 1 | Create developer | 201, `developerId` set | ☐ |
| 2 | Create a second developer with the same email | 409 | ☐ |
| 3 | Get developer by ID | 200 | ☐ |
| 4 | List developers | 200, page contains it | ☐ |
| 5 | PUT developer | 200, all fields replaced, `createdAt` unchanged | ☐ |
| 6 | PATCH developer `{ "city": "Pune" }` | 200, only city changes | ☐ |
| 7 | Search developers `skill=java` / `skill=cobol` | match / `[]` | ☐ |
| 8 | Get developer 99999 | 404 | ☐ |
| 9 | Create project for the developer | 201, owner summary, `memberCount` 1 | ☐ |
| 10 | Create the same title again for the same owner | 409 | ☐ |
| 11 | Create project with `ownerId` 99999 | 404 | ☐ |
| 12 | Get / list projects | 200 | ☐ |
| 13 | PUT project / PATCH `{ "githubUrl": "" }` | 200, untouched fields stay | ☐ |
| 14 | Search projects matching / non-matching skill | list / `[]` | ☐ |
| 15 | Projects for the developer / developer 99999 | list / 404 | ☐ |
| 16 | Restart the app and GET again | data still there | ☐ |
| 17 | Response JSON has no nested entities or recursion | ✔ | ☐ |

## Not included (out of scope for this lab)

Authentication, delete endpoints, and pagination on the project list are not implemented. Bean Validation annotations kept from the starter are applied, but they weren't required.
