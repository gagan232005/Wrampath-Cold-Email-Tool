package com.wrampath.controller;

import com.wrampath.dto.MatchResponse;
import com.wrampath.service.MatchingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matches")
@Tag(name = "Founder Matching", description = "Explainable Java-based founder and startup ranking")
public class MatchingController {

    private final MatchingService matchingService;

    public MatchingController(MatchingService matchingService) {
        this.matchingService = matchingService;
    }

    @GetMapping
    @Operation(summary = "Get all ranked founder matches for the authenticated user")
    public ResponseEntity<List<MatchResponse>> getAllMatches(
            @RequestParam(defaultValue = "false") boolean recalculate) {
        return ResponseEntity.ok(matchingService.getMatchesForCurrentUser(recalculate));
    }

    @GetMapping("/recommended")
    @Operation(summary = "Get recommended founder matches for the authenticated user")
    public ResponseEntity<List<MatchResponse>> getRecommendedMatches(
        @RequestParam(defaultValue = "false") boolean recalculate) {
    return ResponseEntity.ok(
            matchingService.getRecommendedMatchesForCurrentUser(recalculate)
    );
}

    @GetMapping("/top")
    @Operation(summary = "Get top N ranked founder matches")
    public ResponseEntity<List<MatchResponse>> getTopMatches(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(matchingService.getTopMatchesForCurrentUser(Math.max(1, Math.min(limit, 50))));
    }
}
