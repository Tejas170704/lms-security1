# LMS Security Module
Spring Boot 3.5, Spring Security 6, JWT, JPA (H2 by default, MySQL optional).

## Run
Needs JDK 17+ and Maven 3.9+ (IntelliJ's bundled Maven works).

    mvn test        # 8 integration tests
    ./run.sh        # Linux, macOS, Git Bash

Windows PowerShell:

    $env:JWT_SECRET="<32+ random characters>"
    $env:ADMIN_EMAIL="<email>"; $env:ADMIN_PASSWORD="<strong password>"
    mvn spring-boot:run

Swagger UI: http://localhost:8080/swagger-ui.html (use **Authorize** and paste the access token).
MySQL: set `SPRING_PROFILES_ACTIVE=mysql`, `DB_USER`, `DB_PASSWORD` (optional `DB_URL`).

## Configuration
| Property | Default | Meaning |
|---|---|---|
| `app.jwt.secret` (`JWT_SECRET`) | none, required | HMAC key, 32+ bytes |
| `app.jwt.access-expiry` | 15m | Access token life |
| `app.jwt.refresh-expiry` | 7d | Refresh token life |
| `app.lock.max-attempts` / `duration` | 5 / 15m | Account lock |
| `app.cors.allowed-origin` | http://localhost:3000 | React app |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | empty | First admin, created at startup |

## Access rules
| Endpoint | Public | STUDENT | INSTRUCTOR | ADMIN |
|---|---|---|---|---|
| POST /api/auth/register, login, refresh, logout | yes | yes | yes | yes |
| GET /api/me, GET /api/courses | no | yes | yes | yes |
| POST /api/courses | no | no | yes | yes |
| DELETE /api/courses/{id} | no | no | no | yes |
| /api/admin/** | no | no | no | yes |
| Swagger UI and API docs | yes | yes | yes | yes |

## Token flow and design decisions
1. Login returns a 15 minute JWT and a random refresh token. Only the SHA-256 hash of the refresh token is stored.
2. The JWT filter verifies signature and expiry, then loads the user, so role changes and disabling apply at once.
3. Refresh rotates the token: the old one stops working.
4. Logout deletes the refresh token. It is public because holding the token is the proof. An access token already issued stays valid until it expires.
5. After 5 wrong passwords the account is locked (423) for 15 minutes. An admin unlocks it with `PUT /api/admin/users/{id}/status` `{"enabled":true}`.

Not included (bonus): password reset, login audit log, rate limiting.
