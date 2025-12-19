# Docker Setup Guide

## Quick Start

Build and run the complete stack (PostgreSQL + Elasticsearch + Backend):

```bash
docker-compose up --build
```

The backend will be available at:

- **Swagger UI**: http://localhost:8081/swagger-ui.html
- **API Docs**: http://localhost:8081/api-docs
- **Health Check**: http://localhost:8081/actuator/health

## Services

| Service       | Port | Container Name       |
| ------------- | ---- | -------------------- |
| Backend API   | 8081 | clinic-backend       |
| PostgreSQL    | 5432 | clinic-postgres      |
| Elasticsearch | 9200 | clinic-elasticsearch |

## Commands

### Start services

```bash
docker-compose up -d
```

### View logs

```bash
docker-compose logs -f backend
```

### Stop services

```bash
docker-compose down
```

### Stop and remove volumes (clean slate)

```bash
docker-compose down -v
```

### Rebuild backend only

```bash
docker-compose up -d --build backend
```

## Database

PostgreSQL credentials:

- Database: `clinic_erp`
- Username: `postgres`
- Password: `postgres`

Flyway migrations run automatically on startup.

## Troubleshooting

If services fail to start:

1. Check logs: `docker-compose logs backend`
2. Ensure ports 5432, 8081, and 9200 are available
3. Wait for health checks (backend takes ~60s to start)
4. Clean rebuild: `docker-compose down -v && docker-compose up --build`
