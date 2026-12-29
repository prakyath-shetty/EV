# VOLTWAY Deployment

## Local Docker stack

`docker compose up --build` starts PostgreSQL, Redis, the API, and the frontend. The API runs Flyway migrations at startup. `docker compose down` stops the services without deleting the database volume.

## Required configuration

Copy `.env.example` to `.env` and replace the local values. Provider variables should remain `demo` or `rule-based` until the corresponding credentials, terms of service, and integration tests exist.

## Production shape

Use managed PostgreSQL/PostGIS, managed Redis, a container registry, a private API service, a CDN/edge layer for the frontend, centralized logs, Prometheus/Grafana, alerting, and automated backups. AWS-ready deployment should use ECS/EKS or App Runner, RDS, ElastiCache, Secrets Manager, and an object store for validated files. No paid infrastructure is provisioned by this repository.

## Health checks

- API: `GET /actuator/health`
- API docs: `/swagger-ui.html`
- Frontend: nginx serves `/`

Before release, run migration validation, backend tests, frontend build, image vulnerability scans, smoke tests, and rollback verification.

