package com.example.knowledgebase.service;

import com.example.knowledgebase.entity.User;
import com.example.knowledgebase.mapper.UserMapper;
import jakarta.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    public static final String SESSION_USER = "CURRENT_USER";

    private final UserMapper userMapper;

    public AuthService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public Optional<User> login(String username, String password, HttpSession session) {
        Optional<User> user = userMapper.findByUsername(username)
                .filter(found -> MessageDigest.isEqual(
                        found.getPassword().getBytes(StandardCharsets.UTF_8),
                        sha256(password).getBytes(StandardCharsets.UTF_8)
                ));
        user.ifPresent(found -> session.setAttribute(SESSION_USER, found));
        return user;
    }

    public void logout(HttpSession session) {
        session.invalidate();
    }

    public User currentUser(HttpSession session) {
        Object user = session.getAttribute(SESSION_USER);
        if (user instanceof User current) {
            return current;
        }
        throw new IllegalStateException("Unauthenticated");
    }

    private String sha256(String raw) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder();
            for (byte value : hashed) {
                builder.append(String.format("%02x", value));
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is unavailable", ex);
        }
    }
}
