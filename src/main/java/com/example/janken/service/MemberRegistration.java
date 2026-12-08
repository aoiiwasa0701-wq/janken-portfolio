package com.example.janken.service;

import java.util.Locale;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class MemberRegistration implements UserDetailsService {
    private final JdbcTemplate jdbc;
    private final PasswordEncoder passwordEncoder;

    public MemberRegistration(JdbcTemplate jdbc, PasswordEncoder passwordEncoder) {
        this.jdbc = jdbc;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean register(String email, String password) {
        String hash = passwordEncoder.encode(password);
        try {
            jdbc.update("INSERT INTO members (email, password_hash) VALUES (?, ?)",
                    email, hash);
            return true;
        } catch (DuplicateKeyException exception) {
            return false;
        }
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        String email = username.strip().toLowerCase(Locale.ROOT);
        return jdbc.query("SELECT password_hash FROM members WHERE email = ?",
                (row, index) -> User.withUsername(email).password(row.getString("password_hash"))
                        .roles("MEMBER").build(), email)
                .stream().findFirst().orElseThrow(() -> new UsernameNotFoundException("Member not found"));
    }
}
