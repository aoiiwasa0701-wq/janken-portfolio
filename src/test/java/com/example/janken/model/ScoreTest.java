package com.example.janken.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ScoreTest {
    @ParameterizedTest
    @CsvSource({"WIN, 3, 3, 4", "LOSS, 2, 4, 4", "DRAW, 2, 3, 5"})
    void incrementsOnlyTheMatchingCount(Round.Outcome outcome, long wins, long losses, long draws) {
        assertEquals(new Score(wins, losses, draws), new Score(2, 3, 4).add(outcome));
    }

    @ParameterizedTest
    @CsvSource({"-1, 0, 0", "0, -1, 0", "0, 0, -1"})
    void rejectsNegativeCounts(long wins, long losses, long draws) {
        assertThrows(IllegalArgumentException.class, () -> new Score(wins, losses, draws));
    }
}
