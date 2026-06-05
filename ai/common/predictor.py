from __future__ import annotations

from dataclasses import dataclass
from decimal import Decimal, ROUND_HALF_UP

ONE_HUNDRED = Decimal("100.00")
ZERO = Decimal("0.00")


@dataclass(frozen=True)
class WinProbability:
    home_win_probability: Decimal
    away_win_probability: Decimal

    def as_dict(self) -> dict[str, Decimal]:
        return {
            "home_win_probability": self.home_win_probability,
            "away_win_probability": self.away_win_probability,
        }


def _quantize_percent(value: Decimal) -> Decimal:
    return value.quantize(Decimal("0.01"), rounding=ROUND_HALF_UP)


def _clamp_percent(value: Decimal) -> Decimal:
    return max(ZERO, min(ONE_HUNDRED, value))


def predict_win_probability(
    *,
    home_score: int,
    away_score: int,
    inning: str | None = None,
    home_team_id: int | None = None,
    away_team_id: int | None = None,
) -> WinProbability:
    """Return a deterministic, bounded home/away win probability pair.

    This is intentionally simple for the second-batch AI slice: it gives downstream
    services a stable inference surface while leaving room for a trained model to
    replace the scoring formula later.
    """

    score_edge = Decimal(home_score - away_score) * Decimal("7.5")
    inning_bias = Decimal(len(inning or "")) * Decimal("0.1")
    team_bias = Decimal(((home_team_id or 0) - (away_team_id or 0)) % 5) * Decimal("0.05")
    home = _quantize_percent(_clamp_percent(Decimal("50.0") + score_edge + inning_bias + team_bias))
    away = _quantize_percent(ONE_HUNDRED - home)
    return WinProbability(home_win_probability=home, away_win_probability=away)
