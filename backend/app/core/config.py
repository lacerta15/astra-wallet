from typing import List, Union
from pydantic import AnyHttpUrl, field_validator
from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    ENVIRONMENT: str = "development"
    LOG_LEVEL: str = "INFO"
    BACKEND_HOST: str = "0.0.0.0"
    BACKEND_PORT: int = 8000

    # CORS
    BACKEND_CORS_ORIGINS: List[str] = ["*"]

    # Security & Tokens
    SECRET_KEY: str = "astra_dev_secret_key_change_in_production_32bytes_min!"
    ALGORITHM: str = "HS256"
    ACCESS_TOKEN_EXPIRE_MINUTES: int = 15
    REFRESH_TOKEN_EXPIRE_DAYS: int = 30
    PAIRING_CODE_TTL_SECONDS: int = 300
    ADMIN_API_KEY: str = ""
    SERVICE_API_KEY: str = ""

    # WebSocket configuration
    WS_HEARTBEAT_INTERVAL_SECONDS: int = 15
    WS_CONNECTION_TIMEOUT_SECONDS: int = 45

    # Storage (optional for testing, defaults provided)
    DATABASE_URL: str = "sqlite+aiosqlite:///./astra_dev.db"
    REDIS_URL: str = "redis://localhost:6379/0"

    # AI Provider Configuration
    DEFAULT_AI_PROVIDER: str = "mock"
    GEMINI_API_KEY: str = ""
    OPENAI_API_KEY: str = ""
    OPENAI_BASE_URL: str = ""
    ANTHROPIC_API_KEY: str = ""
    GEMINI_MODEL: str = "gemini-1.5-pro"
    OPENAI_MODEL: str = "gpt-4o-mini"
    ANTHROPIC_MODEL: str = "claude-3-5-sonnet-20241022"

    @field_validator("SECRET_KEY")
    @classmethod
    def validate_production_secret_key(cls, v: str, info):
        # Enforce strong secret key in production environment
        data = info.data
        env = data.get("ENVIRONMENT", "development").lower()
        if env == "production":
            if v == "astra_dev_secret_key_change_in_production_32bytes_min!" or len(v) < 32:
                raise ValueError("CRITICAL: Insecure default or weak SECRET_KEY configured in production.")
        return v

    # Trading Service URL
    TRADING_SERVICE_URL: str = "http://localhost:3001"

    model_config = SettingsConfigDict(
        env_file=".env",
        env_file_encoding="utf-8",
        case_sensitive=True,
        extra="ignore",
    )


settings = Settings()

