package com.example.janken.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RoundTest {
    @ParameterizedTest
    @CsvSource({
        "ROCK, ROCK, DRAW",
        "ROCK, SCISSORS, WIN",
        "ROCK, PAPER, LOSS",
        "SCISSORS, ROCK, LOSS",
        "SCISSORS, SCISSORS, DRAW",
        "SCISSORS, PAPER, WIN",
        "PAPER, ROCK, WIN",
        "PAPER, SCISSORS, LOSS",
        "PAPER, PAPER, DRAW"
    })
    void determinesOutcome(Hand player, Hand computer, Round.Outcome expected) {
        assertEquals(expected, new Round(player, computer).outcome());
    }
}
