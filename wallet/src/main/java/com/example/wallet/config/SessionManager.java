package com.example.wallet.config;

import lombok.Getter;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SessionManager {
    private final Map<String, SessionData> sessionStore = new ConcurrentHashMap<>();

    public String createSession(Long userId) {
        String sessionId = userId + "-" + System.currentTimeMillis();
        sessionStore.put(sessionId, new SessionData(userId, LocalDateTime.now()));
        return sessionId;
    }

    public boolean validateSession(String sessionId) {
        return sessionStore.containsKey(sessionId);
    }

    public Long getCustomerId(String sessionId) {
        return sessionStore.get(sessionId).getCustomerId();
    }

    public void removeSession(String sessionId) {
        sessionStore.remove(sessionId);
    }

    @Getter
    private static class SessionData {
        private final Long customerId;
        private final LocalDateTime createdAt;

        public SessionData(Long customerId, LocalDateTime createdAt) {
            this.customerId = customerId;
            this.createdAt = createdAt;
        }
    }
}
