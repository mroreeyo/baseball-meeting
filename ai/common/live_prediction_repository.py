from __future__ import annotations

from dataclasses import dataclass
from decimal import Decimal

LIVE_WIN_PREDICTIONS_TABLE = "live_win_predictions"


@dataclass(frozen=True)
class LiveWinPredictionRecord:
    game_id: int
    inning: str
    home_team_id: int
    away_team_id: int
    home_score: int
    away_score: int
    home_win_probability: Decimal
    away_win_probability: Decimal
    model_version: str
    source: str = "AI_REALTIME"


def build_upsert_live_prediction_sql() -> str:
    return f"""
INSERT INTO {LIVE_WIN_PREDICTIONS_TABLE}
    (game_id, inning, home_team_id, away_team_id, home_score, away_score,
     home_win_probability, away_win_probability, model_version, source)
VALUES
    (%(game_id)s, %(inning)s, %(home_team_id)s, %(away_team_id)s, %(home_score)s, %(away_score)s,
     %(home_win_probability)s, %(away_win_probability)s, %(model_version)s, %(source)s)
ON DUPLICATE KEY UPDATE
    home_score = VALUES(home_score),
    away_score = VALUES(away_score),
    home_win_probability = VALUES(home_win_probability),
    away_win_probability = VALUES(away_win_probability),
    updated_at = CURRENT_TIMESTAMP
""".strip()


def serialize_record(record: LiveWinPredictionRecord) -> dict[str, object]:
    return {
        "game_id": record.game_id,
        "inning": record.inning,
        "home_team_id": record.home_team_id,
        "away_team_id": record.away_team_id,
        "home_score": record.home_score,
        "away_score": record.away_score,
        "home_win_probability": record.home_win_probability,
        "away_win_probability": record.away_win_probability,
        "model_version": record.model_version,
        "source": record.source,
    }
