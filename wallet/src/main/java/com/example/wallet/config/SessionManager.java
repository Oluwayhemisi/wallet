package com.example.wallet.config;

import lombok.Getter;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SessionManager {

    private static final long SESSION_TIMEOUT_MINUTES = 30;

    private final Map<String, SessionData> sessionStore = new ConcurrentHashMap<>();

    public String createSession(Long userId) {
        String sessionId = userId + "-" + System.currentTimeMillis();
        sessionStore.put(sessionId, new SessionData(userId, LocalDateTime.now()));
        return sessionId;
    }

    public boolean validateSession(String sessionId) {
        SessionData data = sessionStore.get(sessionId);
        if (data == null) {
            return false;
        }

        if (data.getCreatedAt().plusMinutes(SESSION_TIMEOUT_MINUTES)
                .isBefore(LocalDateTime.now())) {
            sessionStore.remove(sessionId);
            return false;
        }

        return true;
    }

    public Long getUserId(String sessionId) {
        SessionData data = sessionStore.get(sessionId);
        return data != null ? data.getUserId() : null;
    }

    @Getter
    private static class SessionData {
        private final Long userId;
        private final LocalDateTime createdAt;

        public SessionData(Long userId, LocalDateTime createdAt) {
            this.userId = userId;
            this.createdAt = createdAt;
        }
    }
}

