# Support Ticket Java Backend
Java 17 + Spring Boot 3 + Spring Security + JWT + Spring Data JPA. Uses a local H2 file database by default so it runs without installing PostgreSQL. You can switch the datasource to PostgreSQL in `application.properties`.

## Run
1. Install JDK 17+ and Maven 3.8+.
2. In this folder run: `mvn spring-boot:run`
3. API base: `http://localhost:8080/api`
4. H2 console: `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:file:./data/supportdesk`, user `sa`, blank password).

## API
- `POST /api/auth/register` body: `{ "name":"A User", "email":"a@example.com", "password":"secret1", "role":"CUSTOMER" }`
- `POST /api/auth/login` body: `{ "email":"a@example.com", "password":"secret1" }`
- `GET /api/tickets` Bearer token
- `POST /api/tickets` Bearer token body: `{ "subject":"Login issue", "description":"Cannot sign in", "priority":"HIGH" }`
- `PATCH /api/tickets/{id}` Bearer token body: `{ "status":"IN_PROGRESS" }`
- `GET /api/agents` Bearer token (agent/admin role)

Roles: CUSTOMER, AGENT, ADMIN. For a production deployment, change the JWT secret, use PostgreSQL, restrict CORS origins, and add stronger admin provisioning. This is a fresh Java rebuild, not a byte-for-byte conversion of the unavailable original Python source.