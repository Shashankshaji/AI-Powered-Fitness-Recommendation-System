package com.fitness.aiservice.service;

import com.fitness.aiservice.model.Recommendation;
import com.fitness.aiservice.repository.RecommendationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RecommendationService {

    private final RecommendationRepository recommendationRepository;

    // Get all recommendations for a user
    public List<Recommendation> getUserRecommendation(String userId) {
        return recommendationRepository.findByUserId(userId);
    }

    // Get recommendation for a specific activity safely
    public Optional<Recommendation> getActivityRecommendation(String activityId) {
        return recommendationRepository.findByActivityId(activityId);
    }

    // Optionally: fallback recommendation if missing
    public Recommendation getActivityRecommendationOrDefault(String activityId) {
        return recommendationRepository.findByActivityId(activityId)
                .orElseGet(() -> Recommendation.builder()
                        .activityId(activityId)
                        .recommendation("No recommendation available yet.")
                        .type("fallback")
                        .build()
                );
    }
}