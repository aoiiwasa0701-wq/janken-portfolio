package com.example.janken;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import java.nio.file.Path;
import javax.sql.DataSource;
import com.example.janken.service.RenderDemoMember;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("render")
class RenderDemoTest {
    @TempDir static Path directory;
    @Autowired MockMvc mvc;
    @Autowired RenderDemoMember member;
    @Autowired DataSource dataSource;

    @DynamicPropertySource
    static void scoreFile(DynamicPropertyRegistry registry) {
        registry.add("janken.score-file", () -> directory.resolve("score.txt").toString());
    }

    @Test
    void startsWithInMemoryH2AndDisplaysAWorkingDemoLogin() throws Exception {
        try (var connection = dataSource.getConnection()) {
            assertThat(connection.getMetaData().getURL()).startsWith("jdbc:h2:mem:");
        }
        mvc.perform(get("/login"))
                .andExpect(content().string(containsString(member.getUsername())))
                .andExpect(content().string(containsString(member.getPassword())));
        mvc.perform(formLogin().user(member.getUsername()).password(member.getPassword()))
                .andExpect(authenticated().withUsername(member.getUsername()));
    }
}
