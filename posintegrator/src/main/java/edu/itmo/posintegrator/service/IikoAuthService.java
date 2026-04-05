package edu.itmo.posintegrator.service;

import edu.itmo.posintegrator.client.IikoClient;
import edu.itmo.posintegrator.exception.AuthenticationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class IikoAuthService {

    private final IikoClient iikoClient;

    private final ConcurrentHashMap<String, CachedToken> tokenCache = new ConcurrentHashMap<>();

    public String getValidToken(String apiLogin) {
        CachedToken cached = tokenCache.get(apiLogin);

        if (cached != null && !cached.isExpired()) {
            return cached.token;
        }

        String newToken = fetchNewToken(apiLogin);
        tokenCache.put(apiLogin, new CachedToken(newToken));
        return newToken;
    }

    private String fetchNewToken(String apiLogin) {
        try {
            Map<String, Object> body = Map.of("apiLogin", apiLogin);
            Map<String, Object> response = iikoClient.authenticate(body);
            String token = (String) response.get("token");

            if (token == null) throw new AuthenticationException("Не удалось получить токен от iiko");

            return token;
        } catch (Exception e) {
            throw new AuthenticationException("Ошибка авторизации в iiko: " + e.getMessage());
        }
    }

    private record CachedToken(String token, Instant expiresAt) {
        CachedToken(String token) {
            this(token, Instant.now().plusSeconds(3300)); // ~55 минут
        }

        boolean isExpired() {
            return Instant.now().isAfter(expiresAt);
        }
    }
}