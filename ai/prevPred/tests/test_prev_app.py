from decimal import Decimal

from ai.prevPred.app import app, infer_pre_game_prediction


def test_health_endpoint_returns_200_json(monkeypatch):
    monkeypatch.setenv("PREV_MODEL_VERSION", "prev-smoke-v1")

    response = app.test_client().get("/health")

    assert response.status_code == 200
    assert response.get_json() == {
        "status": "UP",
        "service": "prevPred",
        "model_version": "prev-smoke-v1",
    }


def test_infer_pre_game_prediction_is_bounded_and_balanced():
    prediction = infer_pre_game_prediction(home_team_id=10, away_team_id=20)

    assert Decimal("0") <= prediction.home_win_probability <= Decimal("100")
    assert Decimal("0") <= prediction.away_win_probability <= Decimal("100")
    assert prediction.home_win_probability + prediction.away_win_probability == Decimal("100.00")
