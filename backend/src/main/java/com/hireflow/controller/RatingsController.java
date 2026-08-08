package com.hireflow.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hireflow.config.UserPrincipal;
import com.hireflow.dto.RatingDTO;
import com.hireflow.service.RatingService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class RatingsController {

    @Autowired
    private RatingService ratingService;

    @PostMapping("/projects/{projectId}/ratings")
    public ResponseEntity<RatingDTO.Response> rate(@AuthenticationPrincipal UserPrincipal principal,
                                                     @PathVariable Long projectId,
                                                     @Valid @RequestBody RatingDTO.CreateRequest dto) {
        return ResponseEntity.ok(ratingService.rate(principal.getId(), projectId, dto));
    }

    @GetMapping("/projects/{projectId}/ratings/can-rate")
    public ResponseEntity<Map<String, Boolean>> canRate(@AuthenticationPrincipal UserPrincipal principal,
                                                          @PathVariable Long projectId) {
        return ResponseEntity.ok(Map.of("canRate", ratingService.canRate(principal.getId(), projectId)));
    }

    @GetMapping("/users/{userId}/ratings")
    public ResponseEntity<List<RatingDTO.Response>> getForUser(@PathVariable Long userId) {
        return ResponseEntity.ok(ratingService.getForUser(userId));
    }

    @GetMapping("/users/{userId}/ratings/given")
    public ResponseEntity<List<RatingDTO.Response>> getGivenByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(ratingService.getGivenByUser(userId));
    }

    @GetMapping("/users/{userId}/ratings/summary")
    public ResponseEntity<RatingDTO.UserRatingSummary> getSummary(@PathVariable Long userId) {
        return ResponseEntity.ok(ratingService.getSummaryForUser(userId));
    }
}
