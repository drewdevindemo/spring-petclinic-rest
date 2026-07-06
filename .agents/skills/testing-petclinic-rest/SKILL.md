---
name: testing-petclinic-rest
description: End-to-end test the spring-petclinic-rest REST API via the springdoc Swagger UI. Use when verifying the Spring Boot / Java migration or any REST endpoint changes at runtime.
---

# Testing spring-petclinic-rest end-to-end

The app is a Spring Boot REST backend (no HTML frontend). Test it through the
**springdoc Swagger UI**, which is the interpretable, user-visible way to exercise endpoints.

## Run the app locally
- Java 21 is required (Boot 3.x). `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64`.
- Start: `./mvnw spring-boot:run` (default profile `hsqldb,spring-data-jpa`, security disabled).
- Base URL: `http://localhost:9966/petclinic/`
- Swagger UI: `http://localhost:9966/petclinic/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:9966/petclinic/v3/api-docs`
- Seed data (hsqldb): pet `7` (Samantha) has visits `1,4`; pet types `1..6`.

## High-signal tests for a Boot 2→3 / Java 8→21 migration
These specifically exercise the tricky migration points; reuse/adapt for similar migrations:

1. **Swagger UI + custom OpenAPI metadata** — navigate to the Swagger UI. Expect
   title "REST Petclinic backend Api Documentation" and an **OAS 3.0** badge. This proves the
   app booted (Spring Security 6 filter chain, Hibernate 6) and springfox→springdoc swap works.
   Failure looks like: 404/blank page, old `/swagger-ui.html`, or a generic title.

2. **Hibernate 6 JPQL** — `DELETE /api/pets/7` (a pet that has visits) should return **204**;
   follow-up `GET /api/pets/7` should return **404**. Old hand-written JPQL using raw column
   names (`WHERE pet_id=`) would 500 with `SemanticException: Could not interpret path
   expression 'pet_id'`. Fix is entity property paths (`WHERE visit.pet.id=`).

3. **Validation / generator** — `POST /api/pettypes` with body `{}` should return **400**
   ("name must not be null"); contrast with `{"name":"gecko"}` → **201**. Guards against the
   OpenAPI generator 7.x change that no longer emits `@NotNull` on read-only fields unless the
   schema lists the field as `required`.

## Swagger UI interaction tips
- Expand an operation → "Try it out" → fill params / request body → "Execute".
- The **response code** ("Server response") is the assertion; also check the `errors:` response
  header for validation messages (this app returns bind errors there).
- Editing the JSON request-body textarea: click it, `ctrl+a`, `Delete`, then type the new body.
- Destructive tests (DELETE) mutate the in-memory hsqldb; restart the app to reset seed data if
  you need to re-run.

## Recording
Record the Swagger UI run (browser GUI). Maximize the window first
(`wmctrl -r :ACTIVE: -b add,maximized_vert,maximized_horz`). Annotate with test_start /
assertion (passed/failed) per test. Post ONE PR comment with inline screenshots + attach the
recording and a test-report.md to the final message.

## Devin Secrets Needed
None — the default profile runs fully in-memory with security disabled.
