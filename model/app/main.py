from fastapi import FastAPI

from app.api.routes import health
from app.core.config import settings

app = FastAPI(
    title="Lockroom Model API",
    description="Machine learning and prediction service for Lockroom",
    version=settings.app_version,
)

app.include_router(health.router)
