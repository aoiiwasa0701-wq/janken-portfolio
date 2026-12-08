package com.example.janken.model;

public record Score(long wins, long losses, long draws) {
    public Score {
        if (wins < 0 || losses < 0 || draws < 0) {
            throw new IllegalArgumentException("Score counts must be nonnegative");
        }
    }

    public Score add(Round.Outcome outcome) {
        return switch (outcome) {
            case WIN -> new Score(wins + 1, losses, draws);
            case LOSS -> new Score(wins, losses + 1, draws);
            case DRAW -> new Score(wins, losses, draws + 1);
        };
    }
}
