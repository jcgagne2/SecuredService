package ch.bdt.spike.spring.cloud.sercuredservice.core.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Profile("!redis")
@Slf4j
public class DefaultRightsService implements IRightsService {

    @Override
    public List<String> getRightsForUser(String userId) {
        // La clé de stockage des droits déjà calculés pour ce user
        String key = computeCacheKeyForUser(userId);

        // Recherche d'une éventuelle valeur existante
        List<String> cached = getCachedValue(key);
        // Bingo !!!
        if (cached != null) {
            log.info("Returning cached rights for user {}", userId);
            return cached;
        }

        // Calcul des droits. Peut être assez long...
        List<String> computed = computeRightsForUser(userId);

        // Stockage des droits calculés
        storeCachedValue(key, computed);
        return computed;
    }

    @Override
    public void invalidateRights(String userId) {
    }

    void storeCachedValue(String key, List<String> computed) {
    }

    List<String> getCachedValue(String key) {
        return null;
    }

    String computeCacheKeyForUser(String userId) {
        return "rights:" + userId;
    }

    private List<String> computeRightsForUser(String userId) {
        log.info("Computing rights for user {}", userId);
        try {
            Thread.sleep(10 * 1000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        if ("admin".equals(userId)) {
            return List.of("ROLE_ADMIN");
        }
        return List.of("ROLE_USER");
    }
}
