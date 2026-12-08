package com.example.janken.service;

import com.example.janken.model.Round;
import com.example.janken.model.Score;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class ScoreStore {
    private final Path path;
    private Score score;

    public ScoreStore(@Value("${janken.score-file:data/score.txt}") String filename)
            throws IOException {
        path = Path.of(filename).toAbsolutePath().normalize();
        score = load();
    }

    public synchronized Score current() {
        return score;
    }

    public synchronized void record(Round.Outcome outcome) throws IOException {
        Score updated = score.add(outcome);
        Path directory = Files.createDirectories(path.getParent());
        Path temporary = Files.createTempFile(directory, ".score-", ".tmp");
        try {
            Files.write(temporary, List.of(Long.toString(updated.wins()),
                    Long.toString(updated.losses()), Long.toString(updated.draws())));
            Files.move(temporary, path, StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
            score = updated;
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private Score load() throws IOException {
        List<String> counts;
        try {
            counts = Files.readAllLines(path);
        } catch (NoSuchFileException exception) {
            return new Score(0, 0, 0);
        }
        if (counts.size() != 3) {
            throw new IOException("Invalid score file: " + path);
        }
        try {
            return new Score(Long.parseLong(counts.get(0)), Long.parseLong(counts.get(1)),
                    Long.parseLong(counts.get(2)));
        } catch (IllegalArgumentException exception) {
            throw new IOException("Invalid score file: " + path, exception);
        }
    }
}
