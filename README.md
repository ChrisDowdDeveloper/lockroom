# lockroom

# Lockroom

**Analyze. Compete. Outsmart.**

Lockroom is a machine learning-powered sports analytics and competition platform combining predictive modeling, simulated pick tracking, personal performance analytics, private leagues and optional human-versus-machine competitions.

## Project Status

- Version: 1.0 — Proof of Concept
- Status: In Development
- Target Release: NFL Week 1, 2027
- Current Sprint: Sprint 1 — Project Initialization

## Core Features

- NFL weekly slate
- Sportsbook odds comparison
- Injury reports
- Machine learning predictions
- Bet Check
- Solo pick tracking
- Personal performance analytics
- Private friends leagues
- Beat the Bot competitions
- Automatic pick grading
- Closing-line value
- Survivor competitions
- Model performance report card

## Technology Stack

| Component | Technology |
|---|---|
| Frontend | React 19, TypeScript, Vite |
| Application API | Java 25, Spring Boot 4.1 |
| Architecture | Spring Modulith |
| Build Tool | Maven |
| Model Service | Python 3.13, FastAPI |
| Machine Learning | scikit-learn, Polars |
| Database | PostgreSQL |
| Authentication | Supabase Auth |
| Database Migrations | Flyway |
| Containerization | Docker Compose |
| CI/CD | GitHub Actions |

## Repository Structure

- `web/` — React frontend
- `api/` — Spring Boot application backend
- `model/` — Python machine learning service
- `docs/` — Project documentation and architecture decision records
- `.github/` — GitHub Actions workflows and repository configuration

## Roadmap

### Lockroom 1.0

A functional proof of concept built around a modular monolith and a dedicated machine learning service.

### Lockroom 2.0

An extensible, distributed platform featuring independently deployable services, event-driven architecture and advanced machine learning capabilities.

## Disclaimer

Lockroom is a personal software engineering and machine learning project. All competitions and picks use simulated units. Lockroom does not accept or process real-money wagers.

## Author

Christopher Dowd
