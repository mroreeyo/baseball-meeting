from __future__ import annotations

import os

from flask import Flask, jsonify

from ai.common.live_prediction_repository import (
    LIVE_WIN_PREDICTIONS_TABLE,
    LiveWinPredictionRecord,
)
from ai.common.predictor import WinProbability, predict_win_probability

app = Flask(__name__)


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


@app.get("/health")
def health_endpoint():
    return jsonify(health()), 200


def infer_live_prediction(
    *,
    home_score: int,
    away_score: int,
    inning: str,
    home_team_id: int | None = None,
    away_team_id: int | None = None,
) -> WinProbability:
    return predict_win_probability(
        home_score=home_score,
        away_score=away_score,
        inning=inning,
        home_team_id=home_team_id,
        away_team_id=away_team_id,
    )


def build_live_prediction_record(
    *,
    game_id: int,
    inning: str,
    home_team_id: int,
    away_team_id: int,
    home_score: int,
    away_score: int,
    model_version: str | None = None,
) -> LiveWinPredictionRecord:
    prediction = infer_live_prediction(
        home_score=home_score,
        away_score=away_score,
        inning=inning,
        home_team_id=home_team_id,
        away_team_id=away_team_id,
    )
    return LiveWinPredictionRecord(
        game_id=game_id,
        inning=inning,
        home_team_id=home_team_id,
        away_team_id=away_team_id,
        home_score=home_score,
        away_score=away_score,
        home_win_probability=prediction.home_win_probability,
        away_win_probability=prediction.away_win_probability,
        model_version=model_version or get_model_version(),
    )
