CREATE TABLE IF NOT EXISTS win_probabilities (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    game_id BIGINT NULL,
    team1_id BIGINT NOT NULL,
    team2_id BIGINT NOT NULL,
    team1_win_probability DECIMAL(5,2) NOT NULL,
    team2_win_probability DECIMAL(5,2) NOT NULL,
    prediction_date DATE NOT NULL,
    model_version VARCHAR(64) NOT NULL DEFAULT 'prev-heuristic-v1',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_win_probabilities_date_teams UNIQUE (prediction_date, team1_id, team2_id),
    INDEX idx_win_probabilities_date (prediction_date),
    INDEX idx_win_probabilities_game (game_id),
    INDEX idx_win_probabilities_teams (team1_id, team2_id)
);
