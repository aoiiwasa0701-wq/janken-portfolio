package com.example.janken.model;

import java.util.concurrent.ThreadLocalRandom;

public record Round(Hand player, Hand computer) {
    public static Round play(Hand player) {
        Hand[] hands = Hand.values();
        Hand computer = hands[ThreadLocalRandom.current().nextInt(hands.length)];
        return new Round(player, computer);
    }

    public String message() {
        return switch (outcome()) {
            case WIN -> "あなたの勝ち！";
            case LOSS -> "コンピューターの勝ち！";
            case DRAW -> "あいこ！";
        };
    }

    public Outcome outcome() {
        if (player == computer) {
            return Outcome.DRAW;
        }
        return player.beats(computer) ? Outcome.WIN : Outcome.LOSS;
    }

    public enum Outcome {
        WIN, LOSS, DRAW
    }
}
