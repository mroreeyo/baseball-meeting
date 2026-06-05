from __future__ import annotations

from dataclasses import dataclass
import os
from typing import Mapping
from urllib.parse import quote_plus

REQUIRED_DB_ENV = ("DB_HOST", "DB_NAME", "DB_USER", "DB_PASSWORD")


class MissingDatabaseConfigError(RuntimeError):
    """필수 DB 환경변수가 누락되었을 때 발생합니다."""


@dataclass(frozen=True)
class DatabaseConfig:
    host: str
    port: int
    name: str
    user: str
    password: str
    ssl_mode: str = "preferred"
    charset: str = "utf8mb4"

    def sqlalchemy_url(self) -> str:
        user = quote_plus(self.user)
        password = quote_plus(self.password)
        name = quote_plus(self.name)
        return (
            f"mysql+pymysql://{user}:{password}@{self.host}:{self.port}/{name}"
            f"?charset={quote_plus(self.charset)}&ssl_mode={quote_plus(self.ssl_mode)}"
        )

    def pymysql_kwargs(self) -> dict[str, object]:
        return {
            "host": self.host,
            "port": self.port,
            "user": self.user,
            "password": self.password,
            "database": self.name,
            "charset": self.charset,
            "autocommit": False,
        }

    def redacted(self) -> dict[str, object]:
        return {
            "host": self.host,
            "port": self.port,
            "name": self.name,
            "user": self.user,
            "password": "***",
            "ssl_mode": self.ssl_mode,
            "charset": self.charset,
        }


def load_database_config(env: Mapping[str, str] | None = None) -> DatabaseConfig:
    source = env if env is not None else os.environ
    missing = [key for key in REQUIRED_DB_ENV if not source.get(key)]
    if missing:
        raise MissingDatabaseConfigError(
            "필수 DB 환경변수가 누락되었습니다: " + ", ".join(missing)
        )

    try:
        port = int(source.get("DB_PORT", "3306"))
    except ValueError as exc:
        raise MissingDatabaseConfigError("DB_PORT는 정수여야 합니다.") from exc

    return DatabaseConfig(
        host=source["DB_HOST"],
        port=port,
        name=source["DB_NAME"],
        user=source["DB_USER"],
        password=source["DB_PASSWORD"],
        ssl_mode=source.get("DB_SSL_MODE", "preferred"),
        charset=source.get("DB_CHARSET", "utf8mb4"),
    )


def create_pymysql_connection(config: DatabaseConfig | None = None):
    import pymysql

    resolved = config or load_database_config()
    return pymysql.connect(**resolved.pymysql_kwargs())
