package com.dugout.baseballmeeting.backend.prediction.domain;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.persistence.Table;
import org.junit.jupiter.api.Test;

class LiveWinPredictionMappingTest {

    @Test
    void usesCanonicalLiveWinPredictionsTableName() {
        Table table = LiveWinPrediction.class.getAnnotation(Table.class);

        assertThat(table).isNotNull();
        assertThat(table.name()).isEqualTo("live_win_predictions");
    }
}
