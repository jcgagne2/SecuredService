package ch.bdt.spike.spring.cloud.sercuredservice.core.service;

import java.util.List;

public interface IRightsService {
    @SuppressWarnings("unchecked")
    List<String> getRightsForUser(String userId);

    void invalidateRights(String userId);
}
