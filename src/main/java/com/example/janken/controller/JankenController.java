package com.example.janken.controller;

import com.example.janken.model.Hand;
import com.example.janken.model.Round;
import com.example.janken.service.ScoreStore;
import java.io.IOException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class JankenController {
    private final ScoreStore scoreStore;

    public JankenController(ScoreStore scoreStore) {
        this.scoreStore = scoreStore;
    }

    @ModelAttribute("hands")
    public Hand[] hands() {
        return Hand.values();
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("score", scoreStore.current());
        return "index";
    }

    @GetMapping("/scores")
    public String scores(Model model) {
        model.addAttribute("score", scoreStore.current());
        return "scores";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @PostMapping("/play")
    public String play(@RequestParam("hand") Hand hand, RedirectAttributes redirectAttributes)
            throws IOException {
        if (hand == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a hand");
        }
        Round round = Round.play(hand);
        scoreStore.record(round.outcome());
        redirectAttributes.addFlashAttribute("round", round);
        return "redirect:/";
    }
}
