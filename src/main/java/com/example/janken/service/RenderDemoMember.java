package com.example.janken.service;

import java.util.UUID;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("render")
public class RenderDemoMember implements ApplicationRunner {
    private static final String EMAIL = "janken-demo@example.test";
    private final String password = UUID.randomUUID().toString();
    private final MemberRegistration members;

    public RenderDemoMember(MemberRegistration members) {
        this.members = members;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!members.register(EMAIL, password)) {
            throw new IllegalStateException("Could not initialize the public demo member");
        }
    }

    public String getUsername() {
        return EMAIL;
    }

    public String getPassword() {
        return password;
    }
}
