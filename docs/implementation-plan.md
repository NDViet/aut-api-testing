# Implementation Plan And Status

Last updated: 2026-03-25

## Objectives

- Build a multi-module Java backend that exposes realistic REST and GraphQL APIs for API and end-to-end testing.
- Package the application as a container with optional JaCoCo agent injection for runtime coverage collection.
- Run the app with PostgreSQL via Docker Compose.
- Support selective test execution to demonstrate change-based testing automation and test impact analysis.
- Publish container images to GitHub Container Registry with GitHub Actions.

## Status

| Workstream | Status | Notes |
| --- | --- | --- |
| Multi-module Gradle foundation | Completed | Root build, modules, and dependency management are in place. |
| Domain and API implementation | Completed | Catalog, customer, and ordering flows now expose REST and GraphQL endpoints. |
| Persistence and seed data | Completed | Flyway migrations and startup demo data have been added to the runtime app. |
| Containerization and coverage | Completed | Dockerfile, entrypoint, Compose stack, and JaCoCo agent packaging are in place. |
| Selective testing automation | Completed | Impact resolver script and CI workflow are present and ready for verification. |
| Verification | Completed | `./gradlew test` and `:backend-app:bootJar :backend-app:copyJacocoAgent` both succeeded locally. |

## Definition Of Done

- All modules build under Gradle.
- The backend starts with PostgreSQL through Docker Compose.
- REST and GraphQL endpoints are reachable.
- JaCoCo agent can be enabled in the container without rebuilding the image.
- A smoke-test module can validate the live stack.
- GitHub Actions can build and publish an image to GHCR.
