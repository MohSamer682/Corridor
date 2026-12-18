# Corridor

[![ci](https://github.com/MohSamer682/Corridor/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/MohSamer682/Corridor/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)

**A virtual office where you start a conversation by walking over.**

Remote teams lose the small signals of an office: who is in, who is free, who is already talking. Corridor gives a team its buildings, floors and rooms back, so you can see who is around and go to them.

## Status

In progress. `main` holds the foundation: the build, CI, error handling, module boundary checks and the UI shell. The features are built on branches and move through [stacked pull requests](https://github.com/MohSamer682/Corridor/pulls): sign-in, the 3D office, presence, chat and calls, attendance, meetings, announcements and a Jira board.

To try the features, check out the newest branch in the stack. Its README lists the demo accounts.

## Decisions worth reading

Each choice that would be hard to undo has a short record in [docs/adr](docs/adr). Good ones to start with:

- [One deployable, strict modules](docs/adr/ADR-001-modular-monolith.md). `ModularityTests` fails the build when a module reaches into another's internals.
- [Presence kept in memory](docs/adr/ADR-006-presence-in-memory.md)
- [Room booking](docs/adr/ADR-007-room-booking-constraint.md)
- [Voice and video](docs/adr/ADR-005-webrtc-media.md)

## Run it

You need JDK 21, Node 22 and Docker.

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local   # mvnw.cmd on Windows
cd ui && npm ci && npm run dev                            # second terminal
```

The `local` profile starts PostgreSQL, Mailpit and LiveKit from `compose.yaml`. The API is on http://localhost:8080 and the UI on http://localhost:5173.

## Test

```bash
./mvnw verify                  # unit and integration tests, formatting, Checkstyle, coverage
cd ui && npx vitest run        # component tests
cd ui && npx playwright test   # end to end
```

Integration tests run against a real PostgreSQL in Docker, so Docker has to be running.

## Stack

| Part | Built with |
|---|---|
| Backend | Java 21, Spring Boot 4.1, Spring Modulith, Spring Data JPA, Flyway, PostgreSQL 17 |
| Frontend | React 18, TypeScript, Vite, Tailwind |
| Feature branches add | STOMP over WebSocket, WebRTC, LiveKit, React Three Fiber |

## Configuration

Secrets come from environment variables, not YAML. The `prod` profile needs `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, `FLYWAY_USER` and `FLYWAY_PASSWORD`.

## License

[MIT](LICENSE)
