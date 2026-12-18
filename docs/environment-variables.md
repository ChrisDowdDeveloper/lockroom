# Lockroom — Environment Configuration

## Overview

Lockroom uses environment variables to manage infrastructure configuration, external integrations and sensitive credentials.

The root `.env.example` file documents the available configuration variables. Developers must copy this file to `.env` and populate the required local credentials.

## Local setup

1. Copy `.env.example` to `.env`.
2. Configure the PostgreSQL password.
3. Generate unique model service and job tokens.
4. Start the platform using Docker Compose.

## Configuration reference

| Variable | Consumer | Required in Sprint 1 | Sensitive |
|---|---|---|---|
| APP_ENV | API, Model | Default provided | No |
| POSTGRES_DB | Database | Default provided | No |
| POSTGRES_USER | Database, API | Default provided | No |
| POSTGRES_PASSWORD | Database, API | Yes | Yes |
| API_PORT | Docker Compose | Default provided | No |
| DATABASE_URL | API | Default provided | No* |
| SUPABASE_JWKS_URL | API | No | No |
| ODDS_API_KEY | API | No | Yes |
| MODEL_SERVICE_URL | API | Default provided | No |
| MODEL_SERVICE_TOKEN | API, Model | Yes | Yes |
| JOB_TOKEN | API | Yes | Yes |
| VAPID_PUBLIC_KEY | API | No | No |
| VAPID_PRIVATE_KEY | API | No | Yes |
| RECAP_WEBHOOK_URL | API | No | Yes |
| MODEL_PORT | Docker Compose | Default provided | No |
| MODEL_FILE_URL | Model | No | Conditional |
| WEB_PORT | Docker Compose | Default provided | No |
| VITE_API_URL | Web | Default provided | No |
| VITE_SUPABASE_URL | Web | No | No |
| VITE_SUPABASE_PUBLISHABLE_KEY | Web | No | No |

*Database URLs must be treated as sensitive if they contain credentials. Model file URLs may also be sensitive if they contain signed access tokens.

## Security standards

- Never commit `.env` files containing actual credentials.
- Never expose private credentials through Vite environment variables.
- Use unique credentials for each environment.
- Inject only the required variables into each service.
- Never log sensitive configuration values.
- Rotate credentials immediately if exposed.
- Store production credentials in the deployment provider's secret management system.

## Configuration management

Spring Boot uses strongly typed configuration properties. FastAPI uses Pydantic Settings. React uses a centralized TypeScript environment configuration module.

Docker Compose explicitly maps environment variables to the appropriate containers.

## Production deployment

Production hosting and secret management providers will be selected during the deployment planning phase.