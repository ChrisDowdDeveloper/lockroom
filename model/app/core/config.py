from pydantic import Field, SecretStr
from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    model_config = SettingsConfigDict(
        case_sensitive=False,
        extra="ignore",
    )

    app_name: str = "lockroom-model"
    app_version: str = "0.1.0"

    environment: str = Field(
        default="development",
        validation_alias="APP_ENV",
    )

    model_service_token: SecretStr = SecretStr("")
    model_file_url: str = ""


settings = Settings()
