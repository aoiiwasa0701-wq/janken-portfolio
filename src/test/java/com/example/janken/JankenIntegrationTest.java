package com.example.janken;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.janken.model.Hand;
import com.example.janken.model.Round;
import com.example.janken.model.Score;
import com.example.janken.service.ScoreStore;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:janken-test")
@AutoConfigureMockMvc
class JankenIntegrationTest {
    @TempDir
    static Path directory;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ScoreStore scoreStore;

    @DynamicPropertySource
    static void configureScoreFile(DynamicPropertyRegistry registry) {
        registry.add("janken.score-file", () -> scoreFile().toString());
    }

    @Test
    void playsRoundRendersResultAndPersistsScore() throws Exception {
        Score initial = new Score(0, 0, 0);
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("score", initial))
                .andExpect(content().string(containsString("value=\"ROCK\"")));

        MvcResult result = mvc.perform(post("/play").with(csrf()).param("hand", "ROCK"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andReturn();

        Round round = (Round) result.getFlashMap().get("round");
        assertEquals(Hand.ROCK, round.player());
        Score expected = initial.add(round.outcome());
        mvc.perform(get("/").flashAttrs(result.getFlashMap()))
                .andExpect(status().isOk())
                .andExpect(model().attribute("score", expected))
                .andExpect(content().string(containsString(round.message())));
        assertEquals(expected, new ScoreStore(scoreFile().toString()).current());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "INVALID"})
    void rejectsInvalidHandWithoutRecordingRound(String hand) throws Exception {
        Score before = scoreStore.current();
        mvc.perform(post("/play").with(csrf()).param("hand", hand))
                .andExpect(status().isBadRequest());
        assertEquals(before, scoreStore.current());
    }

    private static Path scoreFile() {
        return directory.resolve("score.txt");
    }
}
