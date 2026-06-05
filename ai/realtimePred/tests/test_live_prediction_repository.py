from decimal import Decimal
import unittest

from ai.common.live_prediction_repository import (
    LIVE_WIN_PREDICTIONS_TABLE,
    LiveWinPredictionRecord,
    build_upsert_live_prediction_sql,
    serialize_record,
)


class LivePredictionRepositoryTest(unittest.TestCase):
    def test_uses_canonical_live_win_predictions_table(self):
        sql = build_upsert_live_prediction_sql()

        self.assertEqual(LIVE_WIN_PREDICTIONS_TABLE, "live_win_predictions")
        self.assertIn("INSERT INTO live_win_predictions", sql)
        self.assertNotIn("live_win_prediction ", sql)

    def test_serializes_record_with_model_version(self):
        record = LiveWinPredictionRecord(
            game_id=1,
            inning="7T",
            home_team_id=10,
            away_team_id=20,
            home_score=3,
            away_score=2,
            home_win_probability=Decimal("62.50"),
            away_win_probability=Decimal("37.50"),
            model_version="gru-live-v1",
        )

        serialized = serialize_record(record)

        self.assertEqual(serialized["model_version"], "gru-live-v1")
        self.assertEqual(serialized["source"], "AI_REALTIME")
