package com.fycs.smartrecruit.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Service
public class AuthTokenStore {

    private static final Logger log = LoggerFactory.getLogger(AuthTokenStore.class);
    private static final String TOKEN_KEY_PREFIX = "login_token:";

    private final Map<Long, LocalTokenEntry> localTokenStore = new ConcurrentHashMap<>();

    @Autowired
    private StringRedisTemplate redisTemplate;

    public void saveToken(Long userId, String token, long ttl, TimeUnit unit) {
        long ttlMillis = unit.toMillis(ttl);
        localTokenStore.put(userId, new LocalTokenEntry(token, Instant.now().toEpochMilli() + ttlMillis));
        try {
            redisTemplate.opsForValue().set(buildKey(userId), token, ttl, unit);
        } catch (RedisConnectionFailureException ex) {
            log.warn("Redis unavailable when saving token for user {}, fallback to in-memory store", userId);
        }
    }

    public String getToken(Long userId) {
        try {
            String token = redisTemplate.opsForValue().get(buildKey(userId));
            if (token != null) {
                return token;
            }
        } catch (RedisConnectionFailureException ex) {
            log.warn("Redis unavailable when reading token for user {}, fallback to in-memory store", userId);
        }
        LocalTokenEntry entry = localTokenStore.get(userId);
        if (entry == null) {
            return null;
        }
        if (entry.expireAtMillis() <= Instant.now().toEpochMilli()) {
            localTokenStore.remove(userId);
            return null;
        }
        return entry.token();
    }

    public void deleteToken(Long userId) {
        localTokenStore.remove(userId);
        try {
            redisTemplate.delete(buildKey(userId));
        } catch (RedisConnectionFailureException ex) {
            log.warn("Redis unavailable when deleting token for user {}, local token removed only", userId);
        }
    }

    private String buildKey(Long userId) {
        return TOKEN_KEY_PREFIX + userId;
    }

    private record LocalTokenEntry(String token, long expireAtMillis) {
    }
}
