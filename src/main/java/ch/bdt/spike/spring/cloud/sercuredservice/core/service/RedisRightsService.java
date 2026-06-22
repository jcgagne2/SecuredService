package ch.bdt.spike.spring.cloud.sercuredservice.core.service;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;

@Service
@RequiredArgsConstructor
@Profile("redis")
public class RedisRightsService extends DefaultRightsService {

    private static final Duration RIGHTS_TTL = Duration.ofHours(1);

    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public void invalidateRights(String userId) {
        redisTemplate.delete(computeCacheKeyForUser(userId));
    }

    void storeCachedValue(String key, List<String> computed) {
        redisTemplate.opsForValue().set(key, computed, RIGHTS_TTL);
    }

    @SuppressWarnings("unchecked")
    List<String> getCachedValue(String key) {
        return (List<String>) redisTemplate.opsForValue().get(key);
    }

}
