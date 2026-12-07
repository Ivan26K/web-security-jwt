# Web-application security: JWT (Tasks 9–10)

Spring Boot 3 + Spring Security 6 REST API secured with **JWT** (HS256, library `jjwt`),
role/authority-based access to routes, and an **audit log of notes**.

## Run
```
mvn spring-boot:run        # http://localhost:8080 (Java 21)
```

## Users
| user   | password   | authorities                                              |
|--------|------------|----------------------------------------------------------|
| admin  | admin123   | ROLE_ADMIN, NOTE_READ, NOTE_WRITE, NOTE_DELETE, AUDIT_READ |
| editor | editor123  | ROLE_EDITOR, NOTE_READ, NOTE_WRITE                       |
| user   | user123    | ROLE_USER, NOTE_READ                                     |

## How JWT works here
1. `POST /api/auth/login` with `{"username","password"}` → `AuthenticationManager` checks the password (BCrypt) and
   `JwtService` returns a signed token. Claims: `sub`, `iss`, `iat`, `exp`, `authorities`.
2. Every next request sends `Authorization: Bearer <token>`.
3. `JwtAuthenticationFilter` verifies the signature and expiry and puts the user with authorities into the `SecurityContext`.
4. `SecurityConfig` checks the authority for the route. No/invalid token → **401**, not enough rights → **403** (also written to the audit).
   The session is `STATELESS`; CSRF is off because the token is sent in a header, not a cookie.

## Routes and access (Task 9)
| method | route                 | required             |
|--------|-----------------------|----------------------|
| GET    | /api/me               | any valid JWT        |
| GET    | /api/notes, /{id}     | NOTE_READ            |
| POST   | /api/notes            | NOTE_WRITE           |
| PUT    | /api/notes/{id}       | NOTE_WRITE           |
| DELETE | /api/notes/{id}       | NOTE_DELETE          |
| GET    | /api/admin/users      | ROLE_ADMIN           |
| GET    | /api/audit/**         | AUDIT_READ           |

## Audit (Task 10)
* `Note` uses Spring Data JPA auditing: `createdBy`, `createdDate`, `lastModifiedBy`, `lastModifiedDate`;
  the auditor is the username from the JWT (`AuditorAware`).
* Every action (LOGIN, LOGIN_FAILED, READ, CREATE, UPDATE, DELETE, ACCESS_DENIED) is stored as an `AuditNote`.

| route                              | what it returns              |
|------------------------------------|------------------------------|
| GET /api/audit                     | all audit notes (newest first) |
| GET /api/audit/{id}                | one audit note               |
| GET /api/audit/notes/{noteId}      | history of one note          |
| GET /api/audit/users/{username}    | actions of one user          |
| GET /api/audit/actions/{action}    | e.g. ACCESS_DENIED           |

## Postman
Import `postman/jwt-security.postman_collection.json`. Run folder **0. Login** first: the login requests save
`adminToken`, `editorToken`, `userToken` into collection variables, and the other requests use them as Bearer tokens.

## Screenshots
* `screenshots/task9/` – 10 requests with JWT to routes with different authorities.
* `screenshots/task10/` – 5 requests with JWT to the audit notes.

## Access tests (Task 7)
`src/test/java/ua/chnu/websec/AccessTest.java` – 10 JUnit 5 + MockMvc tests (`mvn test`):

| # | test | expected |
|---|------|----------|
| 1 | anonymous → GET /api/notes | 401 |
| 2 | user (NOTE_READ) → GET /api/notes | 200 |
| 3 | user → POST /api/notes | 403 |
| 4 | editor (NOTE_WRITE) → POST /api/notes | 201, createdBy=editor |
| 5 | editor → PUT /api/notes/1 | 200, lastModifiedBy=editor |
| 6 | editor → DELETE /api/notes/1 | 403 |
| 7 | admin (NOTE_DELETE) → DELETE /api/notes/1 | 204 |
| 8 | editor → /api/admin/users 403, admin → 200 | role check |
| 9 | real JWT: user → /api/audit 403, admin → 200 | AUDIT_READ |
| 10 | wrong password → 401, forged JWT signature → 401 | |

Summary screenshot: `screenshots/task7/test-summary.jpg` (10 tests, 0 failures).
