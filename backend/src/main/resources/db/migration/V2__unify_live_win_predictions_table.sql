CREATE TABLE IF NOT EXISTS live_win_predictions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    game_id BIGINT NOT NULL,
    inning VARCHAR(16) NOT NULL,
    home_team_id BIGINT NOT NULL,
    away_team_id BIGINT NOT NULL,
    home_score INT NOT NULL DEFAULT 0,
    away_score INT NOT NULL DEFAULT 0,
    home_win_probability DECIMAL(5,2) NOT NULL,
    away_win_probability DECIMAL(5,2) NOT NULL,
    model_version VARCHAR(64) NOT NULL DEFAULT 'gru-live-v1',
    source VARCHAR(32) NOT NULL DEFAULT 'AI_REALTIME',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_live_win_predictions_game_inning UNIQUE (game_id, inning, model_version),
    INDEX idx_live_win_predictions_game (game_id),
    INDEX idx_live_win_predictions_created_at (created_at),
    INDEX idx_live_win_predictions_game_created (game_id, created_at)
);
