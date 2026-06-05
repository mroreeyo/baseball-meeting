from __future__ import annotations

import os

from ai.common.live_prediction_repository import LIVE_WIN_PREDICTIONS_TABLE


def get_model_version() -> str:
    version = os.getenv("REALTIME_MODEL_VERSION")
    if not version:
        raise RuntimeError("REALTIME_MODEL_VERSION 환경변수가 설정되지 않았습니다.")
    return version


def health() -> dict[str, str]:
    return {
        "status": "UP",
        "service": "realtimePred",
        "model_version": get_model_version(),
        "prediction_table": LIVE_WIN_PREDICTIONS_TABLE,
    }
