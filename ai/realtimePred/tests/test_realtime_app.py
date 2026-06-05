from decimal import Decimal

from ai.common.live_prediction_repository import serialize_record
from ai.realtimePred.app import app, build_live_prediction_record, infer_live_prediction


def test_health_endpoint_returns_200_json(monkeypatch):
    monkeypatch.setenv("REALTIME_MODEL_VERSION", "live-smoke-v1")

    response = app.test_client().get("/health")

    assert response.status_code == 200
    assert response.get_json() == {
        "status": "UP",
        "service": "realtimePred",
        "model_version": "live-smoke-v1",
        "prediction_table": "live_win_predictions",
    }


def test_infer_live_prediction_is_bounded_and_balanced():
    prediction = infer_live_prediction(
        home_score=4,
        away_score=2,
        inning="7T",
        home_team_id=10,
        away_team_id=20,
    )

    assert Decimal("0") <= prediction.home_win_probability <= Decimal("100")
    assert Decimal("0") <= prediction.away_win_probability <= Decimal("100")
    assert prediction.home_win_probability + prediction.away_win_probability == Decimal("100.00")


def test_persistence_record_uses_env_model_version(monkeypatch):
    monkeypatch.setenv("REALTIME_MODEL_VERSION", "live-env-v2")

    record = build_live_prediction_record(
        game_id=1,
        inning="9B",
        home_team_id=10,
        away_team_id=20,
        home_score=5,
        away_score=4,
    )

    serialized = serialize_record(record)
    assert serialized["model_version"] == "live-env-v2"
    assert Decimal("0") <= serialized["home_win_probability"] <= Decimal("100")
    assert serialized["home_win_probability"] + serialized["away_win_probability"] == Decimal("100.00")
