from __future__ import annotations

import os


def get_model_version() -> str:
    version = os.getenv("PREV_MODEL_VERSION")
    if not version:
        raise RuntimeError("PREV_MODEL_VERSION 환경변수가 설정되지 않았습니다.")
    return version


def health() -> dict[str, str]:
    return {"status": "UP", "service": "prevPred", "model_version": get_model_version()}
