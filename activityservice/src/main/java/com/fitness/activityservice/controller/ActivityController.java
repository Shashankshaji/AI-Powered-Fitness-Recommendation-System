package com.fitness.activityservice.controller;

import com.fitness.activityservice.dto.ActivityRequest;
import com.fitness.activityservice.dto.ActivityResponse;
import com.fitness.activityservice.model.Activity;
import com.fitness.activityservice.service.ActivityService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/activities")
@AllArgsConstructor
public class ActivityController {
    private final ActivityService activityService;

    // Track new activity
    @PostMapping
    public ResponseEntity<ActivityResponse> trackActivity(
            @RequestBody ActivityRequest request,
            @RequestHeader("X-User-ID") String userId
    ) {
        request.setUserId(userId);
        return ResponseEntity.ok(activityService.trackActivity(request));
    }

    // Get all activities for a user
    @GetMapping
    public ResponseEntity<List<ActivityResponse>> getActivities(
            @RequestHeader("X-User-ID") String userId
    ) {
        return ResponseEntity.ok(activityService.getActivities(userId));
    }

    // ✅ Get single activity by ID (for ActivityDetail page)
    @GetMapping("/{id}")
    public ResponseEntity<ActivityResponse> getActivityById(
            @PathVariable String id
    ) {
        Activity activity = activityService.findById(id);

        ActivityResponse response = activityService.mapToResponse(activity);

        // If recommendation does not exist in MongoDB, set null / empty lists
        if (activity.getRecommendation() == null) {
            response.setRecommendation(null);
            response.setImprovements(Collections.emptyList());
            response.setSuggestions(Collections.emptyList());
            response.setSafety(Collections.emptyList());
        }

        return ResponseEntity.ok(response);
    }
}