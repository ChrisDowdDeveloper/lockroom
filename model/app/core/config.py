from pydantic_settings import BaseSettings


class Settings(BaseSettings):
    app_name: str = "lockroom-model"
    app_version: str = "0.1.0"
    environment: str = "development"


settings = Settings()
