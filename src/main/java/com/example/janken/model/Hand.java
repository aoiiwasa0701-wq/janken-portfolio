package com.example.janken.model;

public enum Hand {
    ROCK("グー", "✊"),
    SCISSORS("チョキ", "✌️"),
    PAPER("パー", "✋");

    private final String label;
    private final String symbol;

    Hand(String label, String symbol) {
        this.label = label;
        this.symbol = symbol;
    }

    public String getLabel() {
        return label;
    }

    public String getSymbol() {
        return symbol;
    }

    public boolean beats(Hand opponent) {
        return switch (this) {
            case ROCK -> opponent == SCISSORS;
            case SCISSORS -> opponent == PAPER;
            case PAPER -> opponent == ROCK;
        };
    }
}
