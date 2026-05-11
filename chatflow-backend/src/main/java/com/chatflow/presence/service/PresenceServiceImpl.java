package com.chatflow.presence.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class PresenceServiceImpl implements PresenceService {

    private static final String PRESENCE_KEY_PREFIX = "presence:user:";

    private final StringRedisTemplate redisTemplate;

    @Value("${chatflow.presence.ttl-seconds:60}")
    private int presenceTtlSeconds;

    @Override
    public void setOnline(Long userId) {
        String key = PRESENCE_KEY_PREFIX + userId;
        redisTemplate.opsForValue().set(key, "online", Duration.ofSeconds(presenceTtlSeconds));
        log.debug("User {} is now online", userId);
    }

    @Override
    public void setOffline(Long userId) {
        String key = PRESENCE_KEY_PREFIX + userId;
        redisTemplate.delete(key);
        log.debug("User {} is now offline", userId);
    }

    @Override
    public void refreshPresence(Long userId) {
        String key = PRESENCE_KEY_PREFIX + userId;
        Boolean exists = redisTemplate.hasKey(key);
        if (Boolean.TRUE.equals(exists)) {
            redisTemplate.expire(key, Duration.ofSeconds(presenceTtlSeconds));
            log.trace("Refreshed presence for user {}", userId);
        } else {
            setOnline(userId);
        }
    }

    @Override
    public boolean isOnline(Long userId) {
        String key = PRESENCE_KEY_PREFIX + userId;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    @Override
    public Map<Long, Boolean> getOnlineStatus(List<Long> userIds) {
        Map<Long, Boolean> result = new HashMap<>();

        if (userIds == null || userIds.isEmpty()) {
            return result;
        }

        for (Long userId : userIds) {
            result.put(userId, isOnline(userId));
        }

        return result;
    }
}
