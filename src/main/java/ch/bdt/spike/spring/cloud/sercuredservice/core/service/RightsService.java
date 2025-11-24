package ch.bdt.spike.spring.cloud.sercuredservice.core.service;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;

@Service
public class RightsService {

    private final RedisTemplate<String, Object> redisTemplate;
    private static final Duration RIGHTS_TTL = Duration.ofHours(1);

    public RightsService(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @SuppressWarnings("unchecked")
    public List<String> getRightsForUser(String userId) {
        String key = "rights:" + userId;
        var cached = (List<String>) redisTemplate.opsForValue().get(key);
        if (cached != null) {
            return cached;
        }
        // Calcul des droits. Peut être assez long.
        var computed = computeRights(userId);
        redisTemplate.opsForValue().set(key, computed, RIGHTS_TTL);
        return computed;
    }

    public void invalidateRights(String userId) {
        redisTemplate.delete("rights:" + userId);
    }

    private List<String> computeRights(String userId) {
        if ("admin".equals(userId)) {
            return List.of("READ", "WRITE", "DELETE");
        }
        return List.of("READ");
    }
}
