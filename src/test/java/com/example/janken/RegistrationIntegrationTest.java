package com.example.janken;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:registration-test",
    "janken.score-file=${java.io.tmpdir}/janken-registration-test/score.txt"
})
@AutoConfigureMockMvc
class RegistrationIntegrationTest {
    private static final String PASSWORD = "test-password-2026";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void clearMembers() {
        jdbc.update("DELETE FROM members");
    }

    @Test
    void rendersRegistrationFormWithCsrfToken() throws Exception {
        mvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("name=\"_csrf\"")))
                .andExpect(content().string(containsString("name=\"email\"")))
                .andExpect(content().string(containsString("name=\"password\"")));
    }

    @Test
    void registersMemberWithNormalizedEmailAndHashedPassword() throws Exception {
        mvc.perform(post("/register").with(csrf())
                        .param("email", " Member@Example.com ").param("password", PASSWORD))
                .andExpect(redirectedUrl("/"))
                .andExpect(flash().attribute("registrationComplete", true));

        String hash = jdbc.queryForObject("SELECT password_hash FROM members WHERE email = ?",
                String.class, "member@example.com");
        assertNotEquals(PASSWORD, hash);
        assertTrue(passwordEncoder.matches(PASSWORD, hash));
    }

    @Test
    void rejectsDuplicateEmailIgnoringCase() throws Exception {
        mvc.perform(post("/register").with(csrf())
                        .param("email", "member@example.com").param("password", PASSWORD))
                .andExpect(redirectedUrl("/"));
        mvc.perform(post("/register").with(csrf())
                        .param("email", "MEMBER@example.com").param("password", PASSWORD))
                .andExpect(model().attributeExists("emailError"))
                .andExpect(content().string(not(containsString(PASSWORD))));
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM members", Integer.class));
    }

    @Test
    void rejectsInvalidEmailAndPassword() throws Exception {
        mvc.perform(post("/register").with(csrf())
                        .param("email", "invalid").param("password", "短".repeat(25)))
                .andExpect(model().attributeExists("emailError", "passwordError"));
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM members", Integer.class));
    }

    @Test
    void rejectsRegistrationWithoutCsrfToken() throws Exception {
        mvc.perform(post("/register").param("email", "member@example.com").param("password", PASSWORD))
                .andExpect(status().isForbidden());
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM members", Integer.class));
    }

    @Test
    void registeredMemberCanLogInAndSeeScores() throws Exception {
        mvc.perform(post("/register").with(csrf())
                .param("email", "player@example.test").param("password", PASSWORD))
                .andExpect(redirectedUrl("/"));
        mvc.perform(formLogin().user("PLAYER@example.test").password(PASSWORD))
                .andExpect(authenticated().withUsername("player@example.test"));
        mvc.perform(formLogin().user("player@example.test").password("wrong-password"))
                .andExpect(unauthenticated());
        mvc.perform(get("/scores")).andExpect(status().isOk())
                .andExpect(content().string(containsString("これまでの対戦成績")));
    }
}
