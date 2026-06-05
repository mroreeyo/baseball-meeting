from __future__ import annotations

import os

from flask import Flask, jsonify

from ai.common.predictor import WinProbability, predict_win_probability

app = Flask(__name__)


def get_model_version() -> str:
    version = os.getenv("PREV_MODEL_VERSION")
    if not version:
        raise RuntimeError("PREV_MODEL_VERSION 환경변수가 설정되지 않았습니다.")
    return version


def health() -> dict[str, str]:
    return {"status": "UP", "service": "prevPred", "model_version": get_model_version()}


@app.get("/health")
def health_endpoint():
    return jsonify(health()), 200


def infer_pre_game_prediction(
    *,
    home_score: int = 0,
    away_score: int = 0,
    home_team_id: int | None = None,
    away_team_id: int | None = None,
) -> WinProbability:
    return predict_win_probability(
        home_score=home_score,
        away_score=away_score,
        inning="PRE",
        home_team_id=home_team_id,
        away_team_id=away_team_id,
    )
