# Corridor

A virtual office for teams that went remote. You get the same buildings, floors and rooms you had on site, you can see who's around, and you start a conversation by walking over, the way you did in the office.

**Status:** early. The project skeleton is in: build, CI, the shared `common` module (domain exceptions and the JSON error handler), the module boundary test, and the UI shell with routing. None of the office features exist yet. The first release is planned to cover sign-in, the office map, presence, chat, voice and video, attendance, meetings and announcements. `docs/adr/` has the decisions already made for those.

## Stack

- Backend: Java 21, Spring Boot 4.1, Spring Modulith, Spring Data JPA, Flyway, PostgreSQL 17.
- Frontend: React 18, TypeScript, Vite, Tailwind.
- Tests: JUnit 5, Testcontainers, Vitest, React Testing Library, Playwright.
- Planned, per the ADRs: STOMP over WebSocket for presence and chat, WebRTC for voice and video (peer to peer for small groups, LiveKit for meetings), React Three Fiber for the office view.

## Run it locally

JDK 21, Node 22 and Docker.

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local   # mvnw.cmd on Windows
cd ui && npm ci && npm run dev
```

The `local` profile starts PostgreSQL, Mailpit and LiveKit from `compose.yaml`. The API is on http://localhost:8080 and the UI on http://localhost:5173.

## Test

```bash
./mvnw verify                  # unit and integration tests, formatting, Checkstyle, coverage
cd ui && npx vitest run        # component tests
cd ui && npx playwright test   # end-to-end
```

Integration tests start PostgreSQL in Docker, so Docker has to be running. CI runs all three plus `npm run lint` and `npm run build`.

## Where things live

| Path | What |
|---|---|
| `src/main/java/com/corridor/office/<module>` | One package per Spring Modulith module. Only `common` so far. `ModularityTests` fails the build if a module reaches into another's internals. |
| `src/main/resources/db/migration` | Flyway migrations, once there's a schema. Hibernate only validates it. |
| `ui/` | The React app. |
| `compose.yaml` | Local PostgreSQL, Mailpit and LiveKit. |
| `docs/adr/` | Architecture decision records. |

## Configuration

Secrets come from environment variables, not YAML. The `prod` profile needs `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, `FLYWAY_USER` and `FLYWAY_PASSWORD`.

## License

[MIT](LICENSE)
