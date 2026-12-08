package com.example.janken.controller;

import com.example.janken.service.MemberRegistration;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RegistrationController {
    private final MemberRegistration members;

    public RegistrationController(MemberRegistration members) {
        this.members = members;
    }

    @GetMapping("/register")
    public String form() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute Registration form, BindingResult errors,
                           Model model, RedirectAttributes redirect) {
        if (errors.hasFieldErrors("email")) {
            model.addAttribute("emailError", "有効なメールアドレスを入力してください。");
        }
        if (errors.hasFieldErrors("password")
                || form.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            model.addAttribute("passwordError", "パスワードは12文字以上、UTF-8で72バイト以内にしてください。");
        }
        model.addAttribute("email", form.email());
        if (model.containsAttribute("emailError") || model.containsAttribute("passwordError")) {
            return "register";
        }
        if (!members.register(form.email(), form.password())) {
            model.addAttribute("emailError", "このメールアドレスはすでに登録されています。");
            return "register";
        }
        redirect.addFlashAttribute("registrationComplete", true);
        return "redirect:/";
    }

    public record Registration(
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Size(min = 12, max = 72) String password) {
        public Registration {
            if (email != null) {
                email = email.strip().toLowerCase(Locale.ROOT);
            }
        }
    }
}
